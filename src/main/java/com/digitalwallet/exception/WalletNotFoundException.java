package com.digitalwallet.exception;

import java.util.UUID;

public class WalletNotFoundException extends WalletException {

    public WalletNotFoundException(UUID walletId) {
        super(ErrorCode.WALLET_NOT_FOUND, "Wallet not found with id: " + walletId);
    }

    public WalletNotFoundException(String message) {
        super(ErrorCode.WALLET_NOT_FOUND, message);
    }
}
