package com.example.customerservice;

import com.example.customerservice.dto.CustomerAddressRequest;
import com.example.customerservice.dto.CustomerAddressResponse;
import com.example.customerservice.dto.CustomerRequest;
import com.example.customerservice.dto.CustomerResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CustomerApiIntegrationTest {
    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void customerAndAddressCrudEndpointsWorkOverHttp() {
        CustomerRequest customerRequest = new CustomerRequest(
                "Nguyen Van A",
                "0901234567",
                "a@example.com",
                "ACTIVE");
        ResponseEntity<CustomerResponse> createdCustomer = restTemplate.postForEntity(
                "/api/customers", customerRequest, CustomerResponse.class);
        assertEquals(HttpStatus.CREATED, createdCustomer.getStatusCode());
        Long customerId = createdCustomer.getBody().id();

        CustomerAddressRequest addressRequest = new CustomerAddressRequest(
                "123 Nguyen Trai", "Ben Thanh", "Quan 1", "TP HCM", true);
        ResponseEntity<CustomerAddressResponse> createdAddress = restTemplate.postForEntity(
                "/api/customers/{id}/addresses", addressRequest, CustomerAddressResponse.class, customerId);
        assertEquals(HttpStatus.CREATED, createdAddress.getStatusCode());
        Long addressId = createdAddress.getBody().id();

        CustomerAddressRequest updatedAddress = new CustomerAddressRequest(
                "456 Le Loi", "Ben Nghe", "Quan 1", "TP HCM", false);
        ResponseEntity<CustomerAddressResponse> addressUpdate = restTemplate.exchange(
                "/api/customers/{customerId}/addresses/{addressId}",
                HttpMethod.PUT,
                new HttpEntity<>(updatedAddress),
                CustomerAddressResponse.class,
                customerId,
                addressId);
        assertEquals(HttpStatus.OK, addressUpdate.getStatusCode());
        assertEquals("456 Le Loi", addressUpdate.getBody().address());

        ResponseEntity<Void> addressDelete = restTemplate.exchange(
                "/api/customers/{customerId}/addresses/{addressId}",
                HttpMethod.DELETE,
                HttpEntity.EMPTY,
                Void.class,
                customerId,
                addressId);
        assertEquals(HttpStatus.NO_CONTENT, addressDelete.getStatusCode());

        CustomerRequest inactiveCustomer = new CustomerRequest(
                "Nguyen Van A", "0901234567", "a@example.com", "INACTIVE");
        restTemplate.put("/api/customers/{id}", inactiveCustomer, customerId);
        ResponseEntity<Void> customerDelete = restTemplate.exchange(
                "/api/customers/{id}", HttpMethod.DELETE, HttpEntity.EMPTY, Void.class, customerId);
        assertEquals(HttpStatus.NO_CONTENT, customerDelete.getStatusCode());
        assertEquals(0, restTemplate.getForObject("/api/customers", CustomerResponse[].class).length);
    }
}
