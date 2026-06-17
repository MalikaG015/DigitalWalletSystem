package com.digitalwallet.integration;

import com.digitalwallet.dto.request.AddMoneyRequest;
import com.digitalwallet.dto.request.TransferRequest;
import com.digitalwallet.dto.response.TransactionResponse;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class TransferIntegrationTest extends AbstractIntegrationTest {

    @Test
    void shouldTransferMoneyBetweenUsers() {
        AddMoneyRequest creditRequest = new AddMoneyRequest();
        creditRequest.setUserId(sourceUserId);
        creditRequest.setAmount(new BigDecimal("100.00"));
        creditRequest.setIdempotencyKey("credit-setup-" + sourceUserId);
        creditRequest.setDescription("Initial funding");

        ResponseEntity<TransactionResponse> creditResponse = restTemplate.exchange(
                "/wallet/add-money",
                HttpMethod.POST,
                authorized(creditRequest, sourceToken),
                TransactionResponse.class
        );
        assertThat(creditResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        TransferRequest transferRequest = new TransferRequest();
        transferRequest.setSourceUserId(sourceUserId);
        transferRequest.setTargetUserId(targetUserId);
        transferRequest.setAmount(new BigDecimal("25.50"));
        transferRequest.setIdempotencyKey("transfer-" + sourceUserId);
        transferRequest.setDescription("Payment");

        ResponseEntity<TransactionResponse> transferResponse = restTemplate.exchange(
                "/wallet/transfer",
                HttpMethod.POST,
                authorized(transferRequest, sourceToken),
                TransactionResponse.class
        );

        assertThat(transferResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(transferResponse.getBody()).isNotNull();
        assertThat(transferResponse.getBody().getAmount()).isEqualByComparingTo(new BigDecimal("25.5000"));
        assertThat(transferResponse.getBody().getType().name()).isEqualTo("TRANSFER");
    }
}
