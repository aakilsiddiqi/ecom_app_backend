package com.ecommerce.detail_service.exception;

public class DetailNotFoundException extends RuntimeException {
    public DetailNotFoundException(String message) {
        super(message);
    }
}
