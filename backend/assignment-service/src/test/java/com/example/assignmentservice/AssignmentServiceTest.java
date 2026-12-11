package com.example.assignmentservice;

import com.example.assignmentservice.client.DeliveryClient;
import com.example.assignmentservice.dto.AssignmentResponse;
import com.example.assignmentservice.dto.DeliveryAssignmentMessage;
import com.example.assignmentservice.dto.DeliveryResponse;
import com.example.assignmentservice.exception.BusinessException;
import com.example.assignmentservice.repository.AssignmentRepository;
import com.example.assignmentservice.service.AssignmentService;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AssignmentServiceTest {
    private final AssignmentRepository repository = mock(AssignmentRepository.class);
    private final DeliveryClient deliveryClient = mock(DeliveryClient.class);
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final AssignmentService service =
            new AssignmentService(repository, deliveryClient, validator, List.of("A", "B"));

    private DeliveryAssignmentMessage valid() {
        return new DeliveryAssignmentMessage(1L, 2L, "Nguyen Van A", "0901234567",
                "123 Nguyen Trai", new BigDecimal("2.5"), "Giao nhanh");
    }

    @Test
    void assignSavesAssignmentAndConfirmsDelivery() {
        when(deliveryClient.getDelivery(1L)).thenReturn(new DeliveryResponse(1L, 2L, "PENDING"));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(repository.countByShipperNameAndStatus("A", "ASSIGNED")).thenReturn(3L);
        when(repository.countByShipperNameAndStatus("B", "ASSIGNED")).thenReturn(1L);

        AssignmentResponse result = service.assign(valid());

        assertEquals("B", result.shipperName());
        verify(deliveryClient).updateStatus(1L, "CONFIRMED");
    }

    @Test
    void invalidMessageIsRejected() {
        DeliveryAssignmentMessage bad = new DeliveryAssignmentMessage(1L, 2L, " ", "abc",
                "", new BigDecimal("-1"), null);
        assertThrows(BusinessException.class, () -> service.assign(bad));
        verifyNoInteractions(deliveryClient);
    }

    @Test
    void nonPendingDeliveryIsRejected() {
        when(deliveryClient.getDelivery(1L)).thenReturn(new DeliveryResponse(1L, 2L, "CANCELLED"));
        assertThrows(BusinessException.class, () -> service.assign(valid()));
        verify(repository, never()).save(any());
    }

    @Test
    void duplicateMessageIsIgnored() {
        when(repository.existsByDeliveryId(1L)).thenReturn(true);
        when(repository.findByDeliveryId(1L)).thenReturn(java.util.Optional.of(new com.example.assignmentservice.entity.Assignment() {{
            setDeliveryId(1L); setShipperName("A"); setReceiverName("x"); setReceiverPhone("y"); setDeliveryAddress("z");
        }}));
        service.assign(valid());
        verify(deliveryClient, never()).updateStatus(any(), any());
    }
}