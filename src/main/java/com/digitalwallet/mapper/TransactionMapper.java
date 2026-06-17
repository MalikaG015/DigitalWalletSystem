package com.digitalwallet.mapper;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.dto.response.TransactionResponse;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public TransactionResponse toResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .walletId(transaction.getWallet().getId())
                .targetWalletId(transaction.getTargetWallet() != null ? transaction.getTargetWallet().getId() : null)
                .type(transaction.getType())
                .status(transaction.getStatus())
                .amount(transaction.getAmount().getAmount())
                .currency(transaction.getAmount().getCurrency())
                .referenceNumber(transaction.getReferenceNumber())
                .description(transaction.getDescription())
                .failureReason(transaction.getFailureReason())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
