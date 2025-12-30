package org.example.config;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum BiometricType {
    FACE,
    FINGERPRINT,
    ID;

    @JsonCreator
    public static BiometricType fromString(String value){
        if(value==null||value.isBlank()){
            throw new IllegalArgumentException("Invalid biometric type: "+value);
        }
        try{
            return BiometricType.valueOf(value.trim().toUpperCase());
        }catch (Exception e){
            throw new IllegalArgumentException("Unknown biometric type");
        }
    }

    @Override
    public String toString() {
        return this.name();
    }
}
