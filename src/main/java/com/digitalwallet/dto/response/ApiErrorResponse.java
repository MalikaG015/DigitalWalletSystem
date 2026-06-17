package com.digitalwallet.dto.response;

import com.digitalwallet.exception.ErrorCode;
import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApiErrorResponse {

    private Instant timestamp;
    private int status;
    private ErrorCode errorCode;
    private String message;
    private List<String> details;
}
