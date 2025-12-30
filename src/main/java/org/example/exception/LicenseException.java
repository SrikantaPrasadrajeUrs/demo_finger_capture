package org.example.exception;

public class LicenseException extends Exception{

    final String message;

    public LicenseException(String message){
        super(message);
        this.message = message;
    }
}
