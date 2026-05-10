package com.ecommerce.product_service.exceptionhandling;

public class ProductException extends RuntimeException{
    public ProductException(String message){
        super(message);
    }
}
