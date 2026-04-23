package com.airline.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> badCreds(
            BadCredentialsException e, HttpServletRequest req) {
        return buildError(HttpStatus.UNAUTHORIZED,
                "Invalid credentials", req);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> illegalArg(
            IllegalArgumentException e, HttpServletRequest req) {
        return buildError(HttpStatus.BAD_REQUEST,
                e.getMessage(), req);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> runtime(
            RuntimeException e, HttpServletRequest req) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        if (e.getMessage() != null) {
            String msg = e.getMessage().toLowerCase();
            if (msg.contains("not found") || msg.contains("no account"))
                status = HttpStatus.NOT_FOUND;
            else if (msg.contains("already registered")
                    || msg.contains("already cancelled")
                    || msg.contains("not available")
                    || msg.contains("not enough"))
                status = HttpStatus.CONFLICT;
            else if (msg.contains("too many failed")
                    || msg.contains("incorrect answer"))
                status = HttpStatus.UNAUTHORIZED;
            else if (msg.contains("tatkal not open")
                    || msg.contains("tatkal closed"))
                status = HttpStatus.FORBIDDEN;
        }
        return buildError(status, e.getMessage(), req);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(
            MethodArgumentNotValidException e,
            HttpServletRequest req) {
        StringBuilder msg = new StringBuilder("Validation failed: ");
        e.getBindingResult().getAllErrors().forEach(err -> {
            String field = ((FieldError) err).getField();
            msg.append(field).append(" - ")
                    .append(err.getDefaultMessage()).append("; ");
        });
        return buildError(HttpStatus.BAD_REQUEST,
                msg.toString().trim(), req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> generic(
            Exception e, HttpServletRequest req) {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred", req);
    }

    private ResponseEntity<Map<String, Object>> buildError(
            HttpStatus status, String message,
            HttpServletRequest req) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.put("path", req.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}