package org.example.exception;

public class InvalidHostConfigurationException  extends Exception{
    String host;
    String port;

    public InvalidHostConfigurationException(String message, String host, String port){
        super(message);
        this.host = host;
        this.port = port;
    }

    @Override
    public String toString() {
        return "Invalid host or port Host: "+host+" port: "+port;
    }
}

