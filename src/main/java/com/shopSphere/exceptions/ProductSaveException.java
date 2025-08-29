package com.shopSphere.exceptions;

public class ProductSaveException extends RuntimeException {
    public ProductSaveException(String message,Throwable cause) {
        super(message,cause);
    }
}
