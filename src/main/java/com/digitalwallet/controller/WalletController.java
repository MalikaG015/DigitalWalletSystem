package com.digitalwallet.controller;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.dto.request.AddMoneyRequest;
import com.digitalwallet.dto.request.TransferRequest;
import com.digitalwallet.dto.response.TransactionResponse;
import com.digitalwallet.exception.InvalidTransactionException;
import com.digitalwallet.mapper.TransactionMapper;
import com.digitalwallet.security.SecurityUtils;
import com.digitalwallet.service.TransactionService;
import com.digitalwallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wallet")
@RequiredArgsConstructor
@Tag(name = "Wallet", description = "Wallet operations (secured)")
@SecurityRequirement(name = "bearerAuth")
public class WalletController {

    private final TransactionService transactionService;
    private final WalletService walletService;
    private final TransactionMapper transactionMapper;

    @PostMapping("/add-money")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add money", description = "Credit wallet balance (idempotent)")
    public TransactionResponse addMoney(@Valid @RequestBody AddMoneyRequest request) {
        SecurityUtils.assertOwnerOrAdmin(request.getUserId());

        var wallet = walletService.getWalletByUserIdOrThrow(request.getUserId());
        Transaction transaction = transactionService.credit(
                wallet.getId(),
                request.getAmount(),
                request.getIdempotencyKey(),
                request.getDescription()
        );
        return transactionMapper.toResponse(transaction);
    }

    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Transfer money", description = "Transfer funds between users (idempotent)")
    public TransactionResponse transfer(@Valid @RequestBody TransferRequest request) {
        SecurityUtils.assertOwnerOrAdmin(request.getSourceUserId());

        if (request.getSourceUserId().equals(request.getTargetUserId())) {
            throw new InvalidTransactionException("Source and target users must be different");
        }

        var sourceWallet = walletService.getWalletByUserIdOrThrow(request.getSourceUserId());
        var targetWallet = walletService.getWalletByUserIdOrThrow(request.getTargetUserId());

        Transaction transaction = transactionService.transfer(
                sourceWallet.getId(),
                targetWallet.getId(),
                request.getAmount(),
                request.getIdempotencyKey(),
                request.getDescription()
        );
        return transactionMapper.toResponse(transaction);
    }
}
