package com.tinomukaro.wiremit.controller;

import java.net.URI;
import java.util.List;

import com.tinomukaro.wiremit.dto.CreateTransferRequest;
import com.tinomukaro.wiremit.dto.TransferResponse;
import com.tinomukaro.wiremit.entity.TransferStatus;
import com.tinomukaro.wiremit.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @PostMapping("/transfers")
    public ResponseEntity<TransferResponse> create(
            @Valid @RequestBody CreateTransferRequest request) {

        TransferResponse response = transferService.create(request);

        return ResponseEntity
                .created(URI.create("/transfers/" + response.id()))
                .body(response);
    }

    @GetMapping("/transfers/{id}")
    public TransferResponse getById(@PathVariable("id") Long id) {
        return transferService.getById(id);
    }

    @PatchMapping("/transfers/{id}/cancel")
    public TransferResponse cancel(@PathVariable("id") Long id) {
        return transferService.cancel(id);
    }

    @GetMapping("/customers/{customerId}/transfers")
    public List<TransferResponse> getCustomerTransfers(
            @PathVariable("customerId") Long customerId,
            @RequestParam(name = "status", required = false)
            TransferStatus status) {

        return transferService.getCustomerTransfers(customerId, status);
    }
}
