package com.movlud.demo_project;

import com.movlud.demo_project.exception.ResourceNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice // This class handles exceptions coming from my REST Controllers.
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)// "When this validation/exception happens, use this method.
    public ResponseEntity<?> handleValidationException (MethodArgumentNotValidException ex ){ // This method receives the exception and returns an HTTP response.
        // later we will build our error response here

        //qisa:  1. MethodArgumentNotValidException yaranir
        //       2. @exceptionHandler bunu tutur
        //       3. spring deyir,MethodArgumentNotValidException yarandi handleValidationException metodu ile parametri cagir


        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        return ResponseEntity.badRequest()
                .body(errors);//"Return HTTP 400 with this response body."
    }

    //       4.   validation neticeleri

    //=====================================

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity <Map<String, Object>> handleResourceNotFound (ResourceNotFoundException ex)
    {
        Map<String,Object> error = new HashMap<>();
        error.put("status", 404);
        error.put ("error", "Not Found");
        error.put("message", ex.getMessage());

        return ResponseEntity.status(404)
                .body(error);
    }



}
