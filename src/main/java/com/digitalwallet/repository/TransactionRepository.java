package com.digitalwallet.repository;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.domain.entity.Wallet;
import com.digitalwallet.domain.enums.TransactionStatus;
import com.digitalwallet.domain.enums.TransactionType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByReferenceNumber(String referenceNumber);

    List<Transaction> findByWallet(Wallet wallet);

    List<Transaction> findByWalletId(UUID walletId);

    @Query("""
            SELECT t FROM Transaction t
            WHERE t.wallet.id = :walletId OR t.targetWallet.id = :walletId
            ORDER BY t.createdAt DESC
            """)
    List<Transaction> findAllByWalletId(@Param("walletId") UUID walletId);

    List<Transaction> findByWalletIdAndStatus(UUID walletId, TransactionStatus status);

    List<Transaction> findByWalletIdAndType(UUID walletId, TransactionType type);

    boolean existsByReferenceNumber(String referenceNumber);
}
