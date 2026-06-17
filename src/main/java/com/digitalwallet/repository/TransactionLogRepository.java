package com.digitalwallet.repository;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.domain.entity.TransactionLog;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionLogRepository extends JpaRepository<TransactionLog, UUID> {

    List<TransactionLog> findByTransaction(Transaction transaction);

    List<TransactionLog> findByTransactionId(UUID transactionId);

    List<TransactionLog> findByTransactionIdOrderByCreatedAtAsc(UUID transactionId);
}
