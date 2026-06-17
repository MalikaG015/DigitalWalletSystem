package com.digitalwallet.mapper;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.domain.entity.User;
import com.digitalwallet.domain.entity.Wallet;
import com.digitalwallet.dto.response.TransactionResponse;
import com.digitalwallet.dto.response.UserResponse;
import com.digitalwallet.dto.response.WalletResponse;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    private final WalletMapper walletMapper;

    public UserMapper(WalletMapper walletMapper) {
        this.walletMapper = walletMapper;
    }

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail().getValue())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .active(user.isActive())
                .wallet(user.getWallet() != null ? walletMapper.toResponse(user.getWallet()) : null)
                .createdAt(user.getCreatedAt())
                .build();
    }
}
