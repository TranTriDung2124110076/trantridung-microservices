package com.example.orderservice;

import com.example.orderservice.client.CustomerClient;
import com.example.orderservice.dto.DeliveryRequest;
import com.example.orderservice.dto.DeliveryResponse;
import com.example.orderservice.entity.ServiceType;
import com.example.orderservice.messaging.DeliveryAssignmentProducer;
import com.example.orderservice.repository.DeliveryRepository;
import com.example.orderservice.repository.ServiceTypeRepository;
import com.example.orderservice.service.DeliveryService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeliveryServiceTest {
    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final ServiceTypeRepository serviceTypeRepository = mock(ServiceTypeRepository.class);
    private final CustomerClient customerClient = mock(CustomerClient.class);
    private final DeliveryAssignmentProducer assignmentProducer = mock(DeliveryAssignmentProducer.class);
    private final DeliveryService deliveryService =
            new DeliveryService(deliveryRepository, serviceTypeRepository, customerClient, assignmentProducer);

    @Test
    void createValidatesCustomerAndCalculatesFeeFromServiceAndWeight() {
        ServiceType serviceType = new ServiceType();
        serviceType.setId(7L);
        serviceType.setBasePrice(new BigDecimal("30000"));
        serviceType.setStatus("ACTIVE");
        when(serviceTypeRepository.findById(7L)).thenReturn(java.util.Optional.of(serviceType));
        when(deliveryRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        DeliveryResponse result = deliveryService.create(new DeliveryRequest(
                4L,
                7L,
                "Nguyen Van A",
                "0901234567",
                "123 Nguyen Trai",
                "Tai lieu",
                new BigDecimal("2.5")
        ));

        verify(customerClient).getCustomer(4L);
        verify(assignmentProducer).sendAssignmentRequest(any());
        assertEquals(new BigDecimal("55000.0"), result.shippingFee());
    }
}
