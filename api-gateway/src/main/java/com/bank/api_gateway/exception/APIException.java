package com.bank.api_gateway.exception;

public class APIException extends RuntimeException{
    public APIException(String message){
        super(message);
    }
}
