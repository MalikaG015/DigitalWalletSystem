package com.digitalwallet.exception;

public abstract class WalletException extends RuntimeException {

    private final ErrorCode errorCode;

    protected WalletException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
