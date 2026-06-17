package com.digitalwallet.service.transaction;

import com.digitalwallet.domain.entity.Wallet;
import com.digitalwallet.exception.InvalidTransactionException;
import com.digitalwallet.exception.WalletNotFoundException;
import com.digitalwallet.repository.WalletRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WalletLockService {

    private final WalletRepository walletRepository;

    public Wallet lockWallet(UUID walletId) {
        return walletRepository.findByIdWithLock(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
    }

    public Wallet lockWalletByUserId(UUID userId) {
        return walletRepository.findByUserIdWithLock(userId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for user id: " + userId));
    }

    public LockedWalletPair lockWalletPair(UUID firstWalletId, UUID secondWalletId) {
        if (firstWalletId.equals(secondWalletId)) {
            throw new InvalidTransactionException("Cannot lock the same wallet twice");
        }

        List<UUID> orderedIds = new ArrayList<>(List.of(firstWalletId, secondWalletId));
        orderedIds.sort(Comparator.naturalOrder());

        Wallet first = lockWallet(orderedIds.get(0));
        Wallet second = lockWallet(orderedIds.get(1));
        return new LockedWalletPair(first, second);
    }

    public record LockedWalletPair(Wallet first, Wallet second) {

        public Wallet resolve(UUID walletId) {
            if (first.getId().equals(walletId)) {
                return first;
            }
            if (second.getId().equals(walletId)) {
                return second;
            }
            throw new WalletNotFoundException(walletId);
        }
    }
}
