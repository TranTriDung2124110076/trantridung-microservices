package com.example.orderservice;

import com.example.orderservice.client.CustomerClient;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.exception.ServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import org.springframework.http.HttpStatus;

class CustomerClientTest {
    private MockRestServiceServer server;
    private CustomerClient customerClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        customerClient = new CustomerClient(builder.baseUrl("http://customer-service").build());
    }

    @Test
    void returnsCustomerWhenCustomerIsActiveAndHasAddress() {
        server.expect(requestTo("http://customer-service/api/customers/8"))
                .andRespond(withSuccess(
                        "{\"id\":8,\"fullName\":\"Test\",\"status\":\"ACTIVE\"}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://customer-service/api/customers/8/addresses"))
                .andRespond(withSuccess(
                        "[{\"id\":1,\"customerId\":8,\"address\":\"123 Main\"}]",
                        MediaType.APPLICATION_JSON));

        assertEquals(8L, customerClient.getCustomer(8L).id());
        server.verify();
    }

    @Test
    void mapsMissingCustomerToNotFound() {
        server.expect(requestTo("http://customer-service/api/customers/99"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThrows(ResourceNotFoundException.class, () -> customerClient.getCustomer(99L));
        server.verify();
    }

    @Test
    void mapsDependencyServerFailureToServiceUnavailable() {
        server.expect(requestTo("http://customer-service/api/customers/8"))
                .andRespond(withServerError());

        assertThrows(ServiceUnavailableException.class, () -> customerClient.getCustomer(8L));
        server.verify();
    }
}
