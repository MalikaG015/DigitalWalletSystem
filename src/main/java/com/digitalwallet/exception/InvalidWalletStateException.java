package com.digitalwallet.exception;

import com.digitalwallet.domain.enums.WalletStatus;
import java.util.UUID;

public class InvalidWalletStateException extends WalletException {

    public InvalidWalletStateException(UUID walletId, WalletStatus status) {
        super(
                ErrorCode.INVALID_WALLET_STATE,
                "Wallet " + walletId + " is not active. Current status: " + status
        );
    }
}
