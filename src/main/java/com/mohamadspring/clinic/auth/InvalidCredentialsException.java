package com.mohamadspring.clinic.auth;


public class InvalidCredentialsException extends RuntimeException{
    public InvalidCredentialsException(){
        super("Invalid email or password");
    }
}
