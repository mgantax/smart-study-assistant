package com.study.assistant.web;

import com.anthropic.errors.AnthropicException;
import com.anthropic.errors.PermissionDeniedException;
import com.anthropic.errors.RateLimitException;
import com.anthropic.errors.UnauthorizedException;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + " " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return build(HttpStatus.BAD_REQUEST, "validation_error", message);
    }

    @ExceptionHandler(RateLimitException.class)
    public ResponseEntity<ErrorResponse> handleRateLimit(RateLimitException ex) {
        log.warn("Anthropic rate limit hit", ex);
        return build(HttpStatus.TOO_MANY_REQUESTS, "rate_limited",
                "Too many requests, try again shortly");
    }

    @ExceptionHandler({UnauthorizedException.class, PermissionDeniedException.class})
    public ResponseEntity<ErrorResponse> handleAuth(AnthropicException ex) {
        log.error("Anthropic rejected our credentials or permissions", ex);
        return build(HttpStatus.BAD_GATEWAY, "ai_misconfigured",
                "AI service is misconfigured");
    }

    @ExceptionHandler(AnthropicException.class)
    public ResponseEntity<ErrorResponse> handleAnthropic(AnthropicException ex) {
        log.error("Anthropic call failed", ex);
        return build(HttpStatus.BAD_GATEWAY, "ai_unavailable",
                "AI service is unavailable");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "internal_error",
                "Unexpected error");
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(error, message));
    }
}
