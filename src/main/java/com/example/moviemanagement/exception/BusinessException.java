package com.example.moviemanagement.exception;

public class BusinessException extends RuntimeException{
    private final String field;

    private BusinessException(String field, String message){
        super(message);
        this.field = field;
    }

    public static BusinessException getException(String message){
        return new BusinessException(null, message);
    }
    public static BusinessException getException(String field, String message){
        return new BusinessException(field, message);
    }

    public String getField() {
        return field;
    }
}
