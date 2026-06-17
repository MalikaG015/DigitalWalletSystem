package com.digitalwallet.controller;

import com.digitalwallet.domain.enums.TransactionStatus;
import com.digitalwallet.domain.enums.TransactionType;
import com.digitalwallet.dto.response.TransactionResponse;
import com.digitalwallet.mapper.TransactionMapper;
import com.digitalwallet.security.SecurityUtils;
import com.digitalwallet.service.TransactionService;
import com.digitalwallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Transaction history (secured)")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;
    private final WalletService walletService;
    private final TransactionMapper transactionMapper;

    @GetMapping
    @Operation(summary = "Get transactions", description = "Retrieve transaction history for a user")
    public List<TransactionResponse> getTransactions(
            @RequestParam UUID userId,
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(required = false) TransactionType type
    ) {
        SecurityUtils.assertOwnerOrAdmin(userId);

        var wallet = walletService.getWalletByUserIdOrThrow(userId);
        List<com.digitalwallet.domain.entity.Transaction> transactions;

        if (status != null) {
            transactions = transactionService.findByWalletIdAndStatus(wallet.getId(), status);
        } else if (type != null) {
            transactions = transactionService.findByWalletIdAndType(wallet.getId(), type);
        } else {
            transactions = transactionService.findAllByWalletId(wallet.getId());
        }

        return transactions.stream().map(transactionMapper::toResponse).toList();
    }
}
