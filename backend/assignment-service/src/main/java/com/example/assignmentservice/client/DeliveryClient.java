package com.example.assignmentservice.client;

import com.example.assignmentservice.dto.DeliveryResponse;
import com.example.assignmentservice.exception.BusinessException;
import com.example.assignmentservice.exception.ResourceNotFoundException;
import com.example.assignmentservice.exception.ServiceUnavailableException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Map;

/** Giao tiếp ĐỒNG BỘ (RestClient) với Delivery Service. */
@Component
public class DeliveryClient {
    private final RestClient restClient;

    public DeliveryClient(RestClient deliveryRestClient) {
        this.restClient = deliveryRestClient;
    }

    public DeliveryResponse getDelivery(Long deliveryId) {
        try {
            DeliveryResponse delivery = restClient.get()
                    .uri("/api/deliveries/{id}", deliveryId)
                    .retrieve()
                    .body(DeliveryResponse.class);
            if (delivery == null) {
                throw new ResourceNotFoundException("Không tìm thấy đơn giao hàng " + deliveryId);
            }
            return delivery;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Không tìm thấy đơn giao hàng " + deliveryId);
        } catch (HttpClientErrorException ex) {
            throw new BusinessException("Delivery Service từ chối yêu cầu");
        } catch (HttpServerErrorException | ResourceAccessException ex) {
            throw new ServiceUnavailableException("Delivery Service hiện không khả dụng");
        }
    }

    public void updateStatus(Long deliveryId, String status) {
        try {
            restClient.put()
                    .uri("/api/deliveries/{id}/status", deliveryId)
                    .body(Map.of("status", status))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException ex) {
            throw new BusinessException("Không cập nhật được trạng thái đơn giao hàng");
        } catch (HttpServerErrorException | ResourceAccessException ex) {
            throw new ServiceUnavailableException("Delivery Service hiện không khả dụng");
        }
    }
}