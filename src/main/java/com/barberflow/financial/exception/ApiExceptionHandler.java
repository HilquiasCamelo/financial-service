package com.barberflow.financial.exception;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class ApiExceptionHandler {
  record Problem(Instant timestamp, int status, String title, String detail, Map<String,String> fields) {}

  @ExceptionHandler(ResourceNotFoundException.class)
  ResponseEntity<Problem> notFound(ResourceNotFoundException ex) {
    return ResponseEntity.status(404).body(new Problem(Instant.now(), 404, "Resource not found", ex.getMessage(), Map.of()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<Problem> invalid(MethodArgumentNotValidException ex) {
    var fields = new LinkedHashMap<String,String>();
    ex.getBindingResult().getFieldErrors().forEach(e -> fields.put(e.getField(), e.getDefaultMessage()));
    return ResponseEntity.badRequest().body(new Problem(Instant.now(), 400, "Validation failed", "Invalid request", fields));
  }
}