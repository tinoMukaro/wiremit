package com.tinomukaro.wiremit.service;

import java.math.BigDecimal;
import java.util.List;

import com.tinomukaro.wiremit.dto.CreateTransferRequest;
import com.tinomukaro.wiremit.dto.TransferResponse;
import com.tinomukaro.wiremit.entity.Customer;
import com.tinomukaro.wiremit.entity.Recipient;
import com.tinomukaro.wiremit.entity.Transfer;
import com.tinomukaro.wiremit.entity.TransferStatus;
import com.tinomukaro.wiremit.repository.CustomerRepository;
import com.tinomukaro.wiremit.repository.RecipientRepository;
import com.tinomukaro.wiremit.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final CustomerRepository customerRepository;
    private final RecipientRepository recipientRepository;
    private final TransferRepository transferRepository;
    private final FeeCalculator feeCalculator;

    @Transactional
    public TransferResponse create(CreateTransferRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResponseStatusException(
                        BAD_REQUEST, "Customer does not exist"));

        Recipient recipient = recipientRepository
                .findByIdAndCustomer_Id(request.recipientId(), customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        BAD_REQUEST,
                        "Recipient does not exist or does not belong to this customer"));

        BigDecimal fee = feeCalculator.calculateFee(request.amount());

        Transfer transfer = new Transfer();
        transfer.setCustomer(customer);
        transfer.setRecipient(recipient);
        transfer.setAmount(request.amount());
        transfer.setFee(fee);
        transfer.setTotal(request.amount().add(fee));
        transfer.setStatus(TransferStatus.PENDING);

        Transfer saved = transferRepository.saveAndFlush(transfer);

        return TransferResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public TransferResponse getById(Long id) {
        Transfer transfer = transferRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Transfer does not exist"));

        return TransferResponse.from(transfer);
    }

    @Transactional
    public TransferResponse cancel(Long id) {
        Transfer transfer = transferRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Transfer does not exist"));

        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new ResponseStatusException(
                    CONFLICT, "Only PENDING transfers can be cancelled");
        }

        transfer.setStatus(TransferStatus.CANCELLED);

        return TransferResponse.from(transfer);
    }

    @Transactional(readOnly = true)
    public List<TransferResponse> getCustomerTransfers(
            Long customerId,
            TransferStatus status) {

        if (!customerRepository.existsById(customerId)) {
            throw new ResponseStatusException(
                    NOT_FOUND, "Customer does not exist");
        }

        List<Transfer> transfers;

        if (status == null) {
            transfers = transferRepository
                    .findByCustomer_IdOrderByCreatedAtDescIdDesc(customerId);
        } else {
            transfers = transferRepository
                    .findByCustomer_IdAndStatusOrderByCreatedAtDescIdDesc(
                            customerId, status);
        }

        return transfers.stream()
                .map(TransferResponse::from)
                .toList();
    }
}
