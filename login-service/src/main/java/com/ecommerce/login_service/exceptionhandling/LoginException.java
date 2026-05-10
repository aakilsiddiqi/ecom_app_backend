package com.ecommerce.login_service.exceptionhandling;

public class LoginException extends RuntimeException{
    public LoginException(String message) {
     super(message);
    }
}
