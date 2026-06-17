package com.digitalwallet.integration;

import com.digitalwallet.dto.request.AddMoneyRequest;
import com.digitalwallet.dto.request.TransferRequest;
import com.digitalwallet.dto.response.TransactionResponse;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class IdempotencyIntegrationTest extends AbstractIntegrationTest {

    @Test
    void shouldReturnSameTransferForDuplicateIdempotencyKey() {
        AddMoneyRequest creditRequest = new AddMoneyRequest();
        creditRequest.setUserId(sourceUserId);
        creditRequest.setAmount(new BigDecimal("200.00"));
        creditRequest.setIdempotencyKey("credit-idem-" + sourceUserId);
        creditRequest.setDescription("Funding");

        restTemplate.exchange(
                "/wallet/add-money",
                HttpMethod.POST,
                authorized(creditRequest, sourceToken),
                TransactionResponse.class
        );

        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setSourceUserId(sourceUserId);
        transferRequest.setTargetUserId(targetUserId);
        transferRequest.setAmount(new BigDecimal("15.00"));
        transferRequest.setIdempotencyKey("idem-transfer-key");
        transferRequest.setDescription("Duplicate-safe transfer");

        ResponseEntity<TransactionResponse> firstResponse = restTemplate.exchange(
                "/wallet/transfer",
                HttpMethod.POST,
                authorized(transferRequest, sourceToken),
                TransactionResponse.class
        );

        ResponseEntity<TransactionResponse> secondResponse = restTemplate.exchange(
                "/wallet/transfer",
                HttpMethod.POST,
                authorized(transferRequest, sourceToken),
                TransactionResponse.class
        );

        assertThat(firstResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(secondResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(firstResponse.getBody()).isNotNull();
        assertThat(secondResponse.getBody()).isNotNull();
        assertThat(firstResponse.getBody().getId()).isEqualTo(secondResponse.getBody().getId());
        assertThat(firstResponse.getBody().getReferenceNumber()).isEqualTo("idem-transfer-key");
    }
}
