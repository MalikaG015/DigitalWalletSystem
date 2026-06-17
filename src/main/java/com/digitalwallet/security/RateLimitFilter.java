package com.digitalwallet.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.digitalwallet.dto.response.ApiErrorResponse;
import com.digitalwallet.exception.ErrorCode;
import com.digitalwallet.exception.RateLimitExceededException;
import com.digitalwallet.infrastructure.redis.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.getPrincipal() instanceof UserPrincipal principal
                && isRateLimitedPath(request)) {
            UUID userId = principal.getId();
            if (!rateLimitService.isAllowed(userId)) {
                writeRateLimitResponse(response, userId);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void writeRateLimitResponse(HttpServletResponse response, UUID userId) throws IOException {
        RateLimitExceededException exception = new RateLimitExceededException(userId);
        ApiErrorResponse body = ApiErrorResponse.builder()
                .timestamp(Instant.now())
                .status(HttpStatus.TOO_MANY_REQUESTS.value())
                .errorCode(ErrorCode.RATE_LIMIT_EXCEEDED)
                .message(exception.getMessage())
                .details(List.of())
                .build();
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType("application/json");
        objectMapper.writeValue(response.getWriter(), body);
    }

    private boolean isRateLimitedPath(HttpServletRequest request) {
        String path = request.getRequestURI();
        return HttpMethod.POST.matches(request.getMethod())
                && (path.startsWith("/wallet/") || path.startsWith("/transactions"));
    }
}
