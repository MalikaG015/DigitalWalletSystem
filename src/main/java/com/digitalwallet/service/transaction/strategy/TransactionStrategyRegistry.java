package com.digitalwallet.service.transaction.strategy;

import com.digitalwallet.domain.enums.TransactionType;
import com.digitalwallet.exception.InvalidTransactionException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class TransactionStrategyRegistry {

    private final Map<TransactionType, TransactionProcessingStrategy> strategies;

    public TransactionStrategyRegistry(List<TransactionProcessingStrategy> strategyList) {
        this.strategies = new EnumMap<>(TransactionType.class);
        for (TransactionProcessingStrategy strategy : strategyList) {
            strategies.put(strategy.supportedType(), strategy);
        }
    }

    public TransactionProcessingStrategy getStrategy(TransactionType type) {
        TransactionProcessingStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new InvalidTransactionException("No strategy registered for transaction type: " + type);
        }
        return strategy;
    }
}
