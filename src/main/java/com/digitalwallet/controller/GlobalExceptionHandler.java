package com.digitalwallet.controller;

import com.digitalwallet.exception.AccessDeniedException;
import com.digitalwallet.exception.AuthenticationFailedException;
import com.digitalwallet.exception.RateLimitExceededException;
import com.digitalwallet.dto.response.ApiErrorResponse;
import com.digitalwallet.exception.ConcurrencyException;
import com.digitalwallet.exception.DuplicateTransactionException;
import com.digitalwallet.exception.DuplicateUserException;
import com.digitalwallet.exception.ErrorCode;
import com.digitalwallet.exception.InsufficientBalanceException;
import com.digitalwallet.exception.InvalidTransactionException;
import com.digitalwallet.exception.InvalidWalletStateException;
import com.digitalwallet.exception.UserNotFoundException;
import com.digitalwallet.exception.WalletException;
import com.digitalwallet.exception.WalletNotFoundException;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        List<String> details = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_ERROR,
                "Validation failed",
                details
        );
    }

    @ExceptionHandler({
            UserNotFoundException.class,
            WalletNotFoundException.class
    })
    public ResponseEntity<ApiErrorResponse> handleNotFound(WalletException exception) {
        return buildResponse(HttpStatus.NOT_FOUND, exception.getErrorCode(), exception.getMessage(), List.of());
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ApiErrorResponse> handleInsufficientBalance(InsufficientBalanceException exception) {
        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, exception.getErrorCode(), exception.getMessage(), List.of());
    }

    @ExceptionHandler({
            DuplicateTransactionException.class,
            DuplicateUserException.class
    })
    public ResponseEntity<ApiErrorResponse> handleConflict(WalletException exception) {
        return buildResponse(HttpStatus.CONFLICT, exception.getErrorCode(), exception.getMessage(), List.of());
    }

    @ExceptionHandler({
            InvalidTransactionException.class,
            InvalidWalletStateException.class,
            IllegalArgumentException.class
    })
    public ResponseEntity<ApiErrorResponse> handleBadRequest(RuntimeException exception) {
        ErrorCode errorCode = exception instanceof WalletException walletException
                ? walletException.getErrorCode()
                : ErrorCode.VALIDATION_ERROR;
        return buildResponse(HttpStatus.BAD_REQUEST, errorCode, exception.getMessage(), List.of());
    }

    @ExceptionHandler(AuthenticationFailedException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthentication(AuthenticationFailedException exception) {
        return buildResponse(HttpStatus.UNAUTHORIZED, exception.getErrorCode(), exception.getMessage(), List.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException exception) {
        return buildResponse(HttpStatus.FORBIDDEN, exception.getErrorCode(), exception.getMessage(), List.of());
    }

    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ApiErrorResponse> handleRateLimit(RateLimitExceededException exception) {
        return buildResponse(HttpStatus.TOO_MANY_REQUESTS, exception.getErrorCode(), exception.getMessage(), List.of());
    }

    @ExceptionHandler({
            ObjectOptimisticLockingFailureException.class,
            ConcurrencyException.class
    })
    public ResponseEntity<ApiErrorResponse> handleConcurrency(RuntimeException exception) {
        return buildResponse(
                HttpStatus.CONFLICT,
                ErrorCode.CONCURRENCY_CONFLICT,
                "Operation failed due to concurrent modification. Please retry.",
                List.of(exception.getMessage())
        );
    }

    @ExceptionHandler(WalletException.class)
    public ResponseEntity<ApiErrorResponse> handleWalletException(WalletException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, exception.getErrorCode(), exception.getMessage(), List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(Exception exception) {
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.INTERNAL_ERROR,
                "An unexpected error occurred",
                List.of(exception.getMessage())
        );
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(
            HttpStatus status,
            ErrorCode errorCode,
            String message,
            List<String> details
    ) {
        ApiErrorResponse body = ApiErrorResponse.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .errorCode(errorCode)
                .message(message)
                .details(details)
                .build();
        return ResponseEntity.status(status).body(body);
    }
}
