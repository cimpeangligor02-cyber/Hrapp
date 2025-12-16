package com.example.hr.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ApiError> handleStatus(ResponseStatusException ex, HttpServletRequest req) {
    return ResponseEntity.status(ex.getStatusCode())
      .body(new ApiError(ex.getReason(), req.getRequestURI(), Instant.now()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
    var msg = ex.getBindingResult().getFieldErrors().stream()
      .findFirst()
      .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
      .orElse("Validation error");
    return ResponseEntity.badRequest().body(new ApiError(msg, req.getRequestURI(), Instant.now()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleOther(Exception ex, HttpServletRequest req) {
    return ResponseEntity.internalServerError()
      .body(new ApiError("Unexpected error", req.getRequestURI(), Instant.now()));
  }
}
