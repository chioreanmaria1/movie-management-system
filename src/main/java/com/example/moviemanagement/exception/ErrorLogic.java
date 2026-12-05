package com.example.moviemanagement.exception;

import org.springframework.validation.BindingResult;

public final class ErrorLogic {
    private ErrorLogic(){}

    public static void addError(BindingResult result, BusinessException exception){
        if(exception.getField() !=null){
            result.rejectValue(exception.getField(), "business", exception.getMessage());
        }
        else{
            result.reject("business", exception.getMessage());
        }
    }
}
