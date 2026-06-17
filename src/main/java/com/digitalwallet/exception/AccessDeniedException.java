package com.digitalwallet.exception;

public class AccessDeniedException extends WalletException {

    public AccessDeniedException(String message) {
        super(ErrorCode.FORBIDDEN, message);
    }
}
