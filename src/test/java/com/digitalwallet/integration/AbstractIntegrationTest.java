package com.digitalwallet.integration;

import com.digitalwallet.dto.request.AddMoneyRequest;
import com.digitalwallet.dto.request.CreateUserRequest;
import com.digitalwallet.dto.request.LoginRequest;
import com.digitalwallet.dto.request.TransferRequest;
import com.digitalwallet.dto.response.AuthResponse;
import com.digitalwallet.dto.response.TransactionResponse;
import com.digitalwallet.dto.response.UserResponse;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
public abstract class AbstractIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("digital_wallet")
            .withUsername("wallet_user")
            .withPassword("wallet_pass");

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:9092");
        registry.add("spring.kafka.listener.auto-startup", () -> "false");
    }

    @Autowired
    protected TestRestTemplate restTemplate;

    protected String sourceEmail;
    protected String targetEmail;
    protected String sourceToken;
    protected UUID sourceUserId;
    protected UUID targetUserId;

    @BeforeEach
    void setUpUsers() {
        sourceEmail = "source-" + UUID.randomUUID() + "@example.com";
        targetEmail = "target-" + UUID.randomUUID() + "@example.com";

        sourceUserId = registerUser(sourceEmail, "Source", "User");
        targetUserId = registerUser(targetEmail, "Target", "User");
        sourceToken = login(sourceEmail);
    }

    protected UUID registerUser(String email, String firstName, String lastName) {
        CreateUserRequest request = new CreateUserRequest();
        request.setEmail(email);
        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setCurrency("USD");
        request.setPassword("password123");

        ResponseEntity<UserResponse> response = restTemplate.postForEntity("/users", request, UserResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return response.getBody().getId();
    }

    protected String login(String email) {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword("password123");

        ResponseEntity<AuthResponse> response = restTemplate.postForEntity("/auth/login", request, AuthResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody().getAccessToken();
    }

    protected HttpEntity<?> authorized(Object body, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }
}
