package com.securebank.transfer.mapper;

import com.securebank.transfer.api.dto.TransferResponse;
import com.securebank.transfer.domain.Transfer;
import org.springframework.stereotype.Component;

@Component
public class TransferMapper {
    public TransferResponse toResponse(Transfer transfer) {
        return TransferResponse.builder().transactionId(transfer.getTransactionId()).sourceAccount(transfer.getSource().getAccountNumber()).destinationAccount(transfer.getDestination().getAccountNumber()).amount(transfer.getAmount()).status(transfer.getStatus()).createdAt(transfer.getCreatedAt()).build();
    }
}
