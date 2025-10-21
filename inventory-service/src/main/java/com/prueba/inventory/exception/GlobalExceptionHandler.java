package com.prueba.inventory.exception;

import com.prueba.inventory.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex) {
        log.error("Runtime exception occurred: {}", ex.getMessage());
        
        ErrorResponse.ErrorDetail errorDetail = new ErrorResponse.ErrorDetail(
                String.valueOf(HttpStatus.NOT_FOUND.value()),
                "NOT_FOUND",
                "Resource Not Found",
                ex.getMessage(),
                null
        );
        
        List<ErrorResponse.ErrorDetail> errors = List.of(errorDetail);
        ErrorResponse errorResponse = new ErrorResponse(errors);
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        log.error("Validation exception occurred: {}", ex.getMessage());
        
        List<ErrorResponse.ErrorDetail> errors = new ArrayList<>();
        
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            ErrorResponse.Source source = new ErrorResponse.Source("/data/attributes/" + fieldError.getField());
            ErrorResponse.ErrorDetail errorDetail = new ErrorResponse.ErrorDetail(
                    String.valueOf(HttpStatus.BAD_REQUEST.value()),
                    "VALIDATION_ERROR",
                    "Validation Failed",
                    fieldError.getDefaultMessage(),
                    source
            );
            errors.add(errorDetail);
        }
        
        ErrorResponse errorResponse = new ErrorResponse(errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("Unexpected exception occurred: {}", ex.getMessage(), ex);
        
        ErrorResponse.ErrorDetail errorDetail = new ErrorResponse.ErrorDetail(
                String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                "INTERNAL_ERROR",
                "Internal Server Error",
                "An unexpected error occurred",
                null
        );
        
        List<ErrorResponse.ErrorDetail> errors = List.of(errorDetail);
        ErrorResponse errorResponse = new ErrorResponse(errors);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
