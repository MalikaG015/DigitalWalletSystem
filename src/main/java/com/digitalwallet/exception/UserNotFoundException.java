package com.digitalwallet.exception;

import java.util.UUID;

public class UserNotFoundException extends WalletException {

    public UserNotFoundException(UUID userId) {
        super(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId);
    }

    public UserNotFoundException(String email) {
        super(ErrorCode.USER_NOT_FOUND, "User not found with email: " + email);
    }
}
