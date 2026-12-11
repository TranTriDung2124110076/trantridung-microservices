package com.example.assignmentservice.service;

import com.example.assignmentservice.client.DeliveryClient;
import com.example.assignmentservice.dto.AssignmentResponse;
import com.example.assignmentservice.dto.DeliveryAssignmentMessage;
import com.example.assignmentservice.dto.DeliveryResponse;
import com.example.assignmentservice.entity.Assignment;
import com.example.assignmentservice.exception.BusinessException;
import com.example.assignmentservice.exception.ResourceNotFoundException;
import com.example.assignmentservice.repository.AssignmentRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AssignmentService {
    private static final Logger log = LoggerFactory.getLogger(AssignmentService.class);

    private final AssignmentRepository assignmentRepository;
    private final DeliveryClient deliveryClient;
    private final Validator validator;
    private final List<String> shippers;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             DeliveryClient deliveryClient,
                             Validator validator,
                             @Value("${assignment.shippers}") List<String> shippers) {
        this.assignmentRepository = assignmentRepository;
        this.deliveryClient = deliveryClient;
        this.validator = validator;
        this.shippers = shippers;
    }

    /**
     * Xử lý yêu cầu phân công:
     * 1) kiểm tra dữ liệu message  2) gọi đồng bộ Delivery Service kiểm tra đơn còn PENDING
     * 3) chọn shipper ít việc nhất, lưu Assignment  4) gọi đồng bộ cập nhật trạng thái đơn -> CONFIRMED.
     */
    @Transactional
    public AssignmentResponse assign(DeliveryAssignmentMessage message) {
        validate(message);

        if (assignmentRepository.existsByDeliveryId(message.deliveryId())) {
            log.warn("Đơn #{} đã được phân công trước đó, bỏ qua message trùng", message.deliveryId());
            return AssignmentResponse.fromEntity(assignmentRepository.findByDeliveryId(message.deliveryId()).orElseThrow());
        }

        DeliveryResponse delivery = deliveryClient.getDelivery(message.deliveryId());
        if (!"PENDING".equalsIgnoreCase(delivery.status())) {
            throw new BusinessException("Đơn #" + delivery.id() + " không ở trạng thái PENDING (hiện tại: "
                    + delivery.status() + ")");
        }

        Assignment assignment = new Assignment();
        assignment.setDeliveryId(message.deliveryId());
        assignment.setShipperName(pickShipper());
        assignment.setReceiverName(message.receiverName().trim());
        assignment.setReceiverPhone(message.receiverPhone().trim());
        assignment.setDeliveryAddress(message.deliveryAddress().trim());
        Assignment saved = assignmentRepository.save(assignment);

        deliveryClient.updateStatus(message.deliveryId(), "CONFIRMED");
        log.info("Đã phân công đơn #{} cho shipper {}", saved.getDeliveryId(), saved.getShipperName());
        return AssignmentResponse.fromEntity(saved);
    }

    public List<AssignmentResponse> getAll() {
        return assignmentRepository.findAll().stream().map(AssignmentResponse::fromEntity).toList();
    }

    public AssignmentResponse getByDeliveryId(Long deliveryId) {
        return assignmentRepository.findByDeliveryId(deliveryId)
                .map(AssignmentResponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Đơn #" + deliveryId + " chưa được phân công"));
    }

    private void validate(DeliveryAssignmentMessage message) {
        if (message == null) {
            throw new BusinessException("Message rỗng");
        }
        Set<ConstraintViolation<DeliveryAssignmentMessage>> violations = validator.validate(message);
        if (!violations.isEmpty()) {
            throw new BusinessException("Message không hợp lệ: " + violations.stream()
                    .map(ConstraintViolation::getMessage).sorted().collect(Collectors.joining("; ")));
        }
    }

    private String pickShipper() {
        return shippers.stream()
                .min(Comparator.comparingLong(s -> assignmentRepository.countByShipperNameAndStatus(s, "ASSIGNED")))
                .orElseThrow(() -> new BusinessException("Chưa cấu hình shipper"));
    }
}