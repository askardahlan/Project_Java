package com.inventori.fnb.controller;
import com.inventori.fnb.dto.ApiError;
import com.inventori.fnb.exception.InsufficientStockException;
import com.inventori.fnb.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler({IllegalArgumentException.class, DuplicateKeyException.class})
    public ResponseEntity<ApiError> badRequest(RuntimeException ex, HttpServletRequest request) { return error(HttpStatus.BAD_REQUEST, ex, request); }
    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiError> conflict(RuntimeException ex, HttpServletRequest request) { return error(HttpStatus.CONFLICT, ex, request); }
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> notFound(RuntimeException ex, HttpServletRequest request) { return error(HttpStatus.NOT_FOUND, ex, request); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> invalid(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream().findFirst().map(e -> e.getField() + ": " + e.getDefaultMessage()).orElse("Request tidak valid");
        return ResponseEntity.badRequest().body(new ApiError(Instant.now(), 400, "Bad Request", message, request.getRequestURI()));
    }
    private ResponseEntity<ApiError> error(HttpStatus status, RuntimeException ex, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), ex.getMessage(), request.getRequestURI()));
    }
}
