package com.digitalwallet.service.transaction;

import com.digitalwallet.domain.entity.Wallet;
import com.digitalwallet.domain.enums.TransactionType;
import com.digitalwallet.domain.valueobject.Money;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TransactionContext {

    private final TransactionType type;
    private final Wallet sourceWallet;
    private final Wallet targetWallet;
    private final Money amount;
    private final String referenceNumber;
    private final String description;
}
