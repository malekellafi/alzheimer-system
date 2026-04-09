package com.alzheimer.patientservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<?> handleNotFound(ResourceNotFoundException ex) {
                Map<String, String> body = new HashMap<>();
                body.put("timestamp", LocalDateTime.now().toString());
                body.put("error", ex.getMessage());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
        }

        @ExceptionHandler(EntityNotFoundException.class)
        public ResponseEntity<?> handleEntityNotFound(EntityNotFoundException ex) {
                Map<String, String> body = new HashMap<>();
                body.put("timestamp", LocalDateTime.now().toString());
                body.put("error", ex.getMessage());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException ex) {
                Map<String, String> body = new HashMap<>();
                body.put("timestamp", LocalDateTime.now().toString());
                body.put("error", ex.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<?> handleGeneric(Exception ex) {
                Map<String, String> body = new HashMap<>();
                body.put("timestamp", LocalDateTime.now().toString());
                body.put("error", "An internal error occurred: " + ex.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
        }

        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<?> handleIllegalState(IllegalStateException ex) {
                Map<String, String> body = new HashMap<>();
                body.put("timestamp", LocalDateTime.now().toString());
                body.put("error", "Unauthorized action: " + ex.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }

        @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
        public ResponseEntity<?> handleDataIntegrityViolationException(
                        org.springframework.dao.DataIntegrityViolationException ex) {
                Map<String, String> body = new HashMap<>();
                body.put("timestamp", LocalDateTime.now().toString());
                body.put("error",
                                "Data integrity violation. Check if the value already exists (e.g. duplicate username or code).");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }

        @ExceptionHandler(org.hibernate.exception.ConstraintViolationException.class)
        public ResponseEntity<?> handleConstraintViolationException(
                        org.hibernate.exception.ConstraintViolationException ex) {
                Map<String, String> body = new HashMap<>();
                body.put("timestamp", LocalDateTime.now().toString());
                body.put("error", "Constraint violation. A unique value is already in use.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }
}
