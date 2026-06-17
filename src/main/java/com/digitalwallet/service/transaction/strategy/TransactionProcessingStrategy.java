package com.digitalwallet.service.transaction.strategy;

import com.digitalwallet.domain.entity.Transaction;
import com.digitalwallet.domain.enums.TransactionType;
import com.digitalwallet.service.transaction.TransactionContext;

public interface TransactionProcessingStrategy {

    TransactionType supportedType();

    Transaction execute(TransactionContext context);
}
