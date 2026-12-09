package com.tinomukaro.wiremit.dto;

import com.tinomukaro.wiremit.entity.Transfer;
import com.tinomukaro.wiremit.entity.TransferStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        Long id,
        Long customerId,
        Long recipientId,
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total,
        TransferStatus status,
        Instant createdAt
) {

    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getCustomer().getId(),
                transfer.getRecipient().getId(),
                transfer.getAmount(),
                transfer.getFee(),
                transfer.getTotal(),
                transfer.getStatus(),
                transfer.getCreatedAt()
        );
    }
}
