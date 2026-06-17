package com.digitalwallet.exception;

public class DuplicateUserException extends WalletException {

    public DuplicateUserException(String email) {
        super(ErrorCode.DUPLICATE_USER, "User already exists with email: " + email);
    }
}
