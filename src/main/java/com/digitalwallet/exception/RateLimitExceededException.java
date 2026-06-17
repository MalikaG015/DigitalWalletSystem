package com.digitalwallet.exception;

import java.util.UUID;

public class RateLimitExceededException extends WalletException {

    public RateLimitExceededException(UUID userId) {
        super(ErrorCode.RATE_LIMIT_EXCEEDED, "Rate limit exceeded for user: " + userId);
    }
}
