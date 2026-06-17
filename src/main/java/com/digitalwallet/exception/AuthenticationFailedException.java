package com.digitalwallet.exception;

public class AuthenticationFailedException extends WalletException {

    public AuthenticationFailedException(String message) {
        super(ErrorCode.UNAUTHORIZED, message);
    }
}
