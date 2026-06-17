package com.digitalwallet.service;

import com.digitalwallet.domain.entity.Wallet;
import com.digitalwallet.domain.enums.WalletStatus;
import java.util.Optional;
import java.util.UUID;

public interface WalletService {

    Wallet createWalletForUser(UUID userId, String currency);

    Optional<Wallet> findByUserId(UUID userId);

    Optional<Wallet> findById(UUID walletId);

    Wallet updateStatus(UUID walletId, WalletStatus status);

    Wallet getWalletByUserIdOrThrow(UUID userId);
}
