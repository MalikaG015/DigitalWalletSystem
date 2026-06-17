package com.digitalwallet.service.impl;

import com.digitalwallet.domain.entity.User;
import com.digitalwallet.domain.entity.Wallet;
import com.digitalwallet.domain.enums.WalletStatus;
import com.digitalwallet.domain.valueobject.Money;
import com.digitalwallet.exception.UserNotFoundException;
import com.digitalwallet.exception.WalletNotFoundException;
import com.digitalwallet.infrastructure.redis.WalletBalanceCacheService;
import com.digitalwallet.repository.UserRepository;
import com.digitalwallet.repository.WalletRepository;
import com.digitalwallet.service.WalletService;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final WalletBalanceCacheService walletBalanceCacheService;

    @Override
    @Transactional
    public Wallet createWalletForUser(UUID userId, String currency) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (walletRepository.existsByUserId(userId)) {
            return walletRepository.findByUserId(userId)
                    .orElseThrow(() -> new WalletNotFoundException("Wallet not found for user id: " + userId));
        }

        Wallet wallet = Wallet.builder()
                .user(user)
                .balance(Money.zero(currency))
                .status(WalletStatus.ACTIVE)
                .build();

        Wallet savedWallet = walletRepository.save(wallet);
        user.setWallet(savedWallet);
        return savedWallet;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Wallet> findByUserId(UUID userId) {
        return walletRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Wallet> findById(UUID walletId) {
        return walletRepository.findById(walletId)
                .map(wallet -> {
                    walletBalanceCacheService.getBalance(walletId).ifPresent(cached ->
                            wallet.setBalance(cached));
                    return wallet;
                });
    }

    @Override
    @Transactional
    public Wallet updateStatus(UUID walletId, WalletStatus status) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
        wallet.setStatus(status);
        return walletRepository.save(wallet);
    }

    @Override
    public Wallet getWalletByUserIdOrThrow(UUID userId) {
        Wallet wallet = findByUserId(userId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for user id: " + userId));
        walletBalanceCacheService.getBalance(wallet.getId()).ifPresent(wallet::setBalance);
        return wallet;
    }
}
