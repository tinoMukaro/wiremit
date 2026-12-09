package com.tinomukaro.wiremit.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.tinomukaro.wiremit.dto.CreateTransferRequest;
import com.tinomukaro.wiremit.dto.TransferResponse;
import com.tinomukaro.wiremit.entity.TransferStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TransferApiTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${local.server.port}")
    private int port;

    private RestClient client;
    private Long customerId;
    private Long recipientId;

    private final List<Long> customerIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        client = RestClient.create("http://localhost:" + port);

        customerId = newCustomer();

        recipientId = jdbcTemplate.queryForObject(
                """
                INSERT INTO recipients (customer_id, name)
                VALUES (?, ?)
                RETURNING id
                """,
                Long.class,
                customerId,
                "API test recipient");
    }

    @AfterEach
    void cleanUp() {
        for (Long id : customerIds) {
            jdbcTemplate.update(
                    "DELETE FROM transfers WHERE customer_id = ?", id);
            jdbcTemplate.update(
                    "DELETE FROM recipients WHERE customer_id = ?", id);
            jdbcTemplate.update(
                    "DELETE FROM customers WHERE id = ?", id);
        }

        customerIds.clear();
    }

    @Test
    void createsAndFetchesTransfer() {
        ResponseEntity<TransferResponse> response =
                createTransfer(customerId, "100.00");

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        TransferResponse created = response.getBody();

        assertNotNull(created);
        assertNotNull(created.id());
        assertNotNull(created.createdAt());
        assertEquals(customerId, created.customerId());
        assertEquals(recipientId, created.recipientId());
        assertEquals(new BigDecimal("3.00"), created.fee());
        assertEquals(new BigDecimal("103.00"), created.total());
        assertEquals(TransferStatus.PENDING, created.status());

        TransferResponse fetched = client.get()
                .uri("/transfers/{id}", created.id())
                .retrieve()
                .body(TransferResponse.class);

        assertNotNull(fetched);
        assertEquals(created.id(), fetched.id());
        assertEquals(new BigDecimal("103.00"), fetched.total());
    }

    @Test
    void rejectsInvalidAmountWithoutSaving() {
        HttpClientErrorException.BadRequest error = assertThrows(
                HttpClientErrorException.BadRequest.class,
                () -> createTransfer(customerId, "9.99"));

        assertTrue(error.getResponseBodyAsString()
                .contains("Amount must be at least USD 10.00"));

        assertEquals(0, transferCount(customerId));
    }

    @Test
    void rejectsAnotherCustomersRecipient() {
        Long otherCustomerId = newCustomer();

        HttpClientErrorException.BadRequest error = assertThrows(
                HttpClientErrorException.BadRequest.class,
                () -> createTransfer(otherCustomerId, "100.00"));

        assertTrue(error.getResponseBodyAsString()
                .contains("does not belong"));

        assertEquals(0, transferCount(otherCustomerId));
    }

    @Test
    void cancelsPendingTransferAndRejectsSecondCancellation() {
        TransferResponse created =
                createTransfer(customerId, "50.00").getBody();

        assertNotNull(created);

        TransferResponse cancelled = client.patch()
                .uri("/transfers/{id}/cancel", created.id())
                .retrieve()
                .body(TransferResponse.class);

        assertNotNull(cancelled);
        assertEquals(TransferStatus.CANCELLED, cancelled.status());

        TransferResponse fetched = client.get()
                .uri("/transfers/{id}", created.id())
                .retrieve()
                .body(TransferResponse.class);

        assertNotNull(fetched);
        assertEquals(TransferStatus.CANCELLED, fetched.status());

        HttpClientErrorException.Conflict error = assertThrows(
                HttpClientErrorException.Conflict.class,
                () -> client.patch()
                        .uri("/transfers/{id}/cancel", created.id())
                        .retrieve()
                        .toBodilessEntity());

        assertTrue(error.getResponseBodyAsString()
                .contains("Only PENDING transfers can be cancelled"));
    }

    private ResponseEntity<TransferResponse> createTransfer(
            Long senderId, String amount) {

        CreateTransferRequest request = new CreateTransferRequest(
                senderId,
                recipientId,
                new BigDecimal(amount));

        return client.post()
                .uri("/transfers")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toEntity(TransferResponse.class);
    }

    private Long newCustomer() {
        Long id = jdbcTemplate.queryForObject(
                """
                INSERT INTO customers (name, email)
                VALUES (?, ?)
                RETURNING id
                """,
                Long.class,
                "API test customer",
                "api-test-" + UUID.randomUUID() + "@example.com");

        customerIds.add(id);
        return id;
    }

    private int transferCount(Long senderId) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM transfers WHERE customer_id = ?",
                Integer.class,
                senderId);
    }
}
