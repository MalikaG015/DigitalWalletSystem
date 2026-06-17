package com.digitalwallet.mapper;

import com.digitalwallet.domain.entity.Wallet;
import com.digitalwallet.dto.response.WalletResponse;
import org.springframework.stereotype.Component;

@Component
public class WalletMapper {

    public WalletResponse toResponse(Wallet wallet) {
        return WalletResponse.builder()
                .id(wallet.getId())
                .userId(wallet.getUser().getId())
                .balance(wallet.getBalance().getAmount())
                .currency(wallet.getBalance().getCurrency())
                .status(wallet.getStatus())
                .createdAt(wallet.getCreatedAt())
                .build();
    }
}
