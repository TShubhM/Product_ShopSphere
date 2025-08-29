package com.shopSphere.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    //    @ExceptionHandler(Exception.class)
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<String> productNotFoundHandle(ProductNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(ProductSaveException.class)
    public ResponseEntity<Map<String, Object>> handleProductSaveException(ProductSaveException ex) {
        Map<String, Object> errorBody = new HashMap<>();
        errorBody.put("Timestamp", LocalDateTime.now());
        errorBody.put("Error", "Product Save Failed");
        errorBody.put("Message", ex.getMessage());
        errorBody.put("Statis", HttpStatus.INTERNAL_SERVER_ERROR.value());
        return new ResponseEntity<>(errorBody, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
