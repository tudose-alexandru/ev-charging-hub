package org.example.controller;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        Map<String, Object> body = baseBody(404, "Not Found", ex.getMessage(), request);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, WebRequest request) {
        List<Map<String, Object>> errors = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .map(error -> {
                    Map<String, Object> e = new HashMap<>();
                    e.put("object", error.getObjectName());
                    if (error instanceof FieldError fe) {
                        e.put("field", fe.getField());
                        e.put("rejectedValue", fe.getRejectedValue());
                    }
                    e.put("message", error.getDefaultMessage());
                    return e;
                })
                .collect(Collectors.toList());

        Map<String, Object> body = baseBody(400, "Bad Request", "Validation failed", request);
        body.put("errors", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
        List<Map<String, Object>> errors = ex.getConstraintViolations()
                .stream()
                .map(this::violationToMap)
                .collect(Collectors.toList());

        Map<String, Object> body = baseBody(400, "Bad Request", "Constraint violation", request);
        body.put("errors", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResourceFound(org.springframework.web.servlet.resource.NoResourceFoundException ex, WebRequest request) {
        Map<String, Object> body = baseBody(404, "Not Found", ex.getMessage(), request);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex, WebRequest request) {
        Map<String, Object> body = baseBody(500, "Internal Server Error", ex.getMessage(), request);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    private Map<String, Object> baseBody(int status, String error, String message, WebRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", OffsetDateTime.now());
        body.put("status", status);
        body.put("error", error);
        body.put("message", message);
        if (request instanceof ServletWebRequest swr) {
            body.put("path", swr.getRequest().getRequestURI());
        }
        return body;
    }

    private Map<String, Object> violationToMap(ConstraintViolation<?> v) {
        Map<String, Object> e = new HashMap<>();
        e.put("property", v.getPropertyPath() != null ? v.getPropertyPath().toString() : null);
        e.put("invalidValue", v.getInvalidValue());
        e.put("message", v.getMessage());
        return e;
    }
}
