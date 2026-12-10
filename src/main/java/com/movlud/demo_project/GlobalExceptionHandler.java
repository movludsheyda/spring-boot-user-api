package com.movlud.demo_project;

import com.movlud.demo_project.exception.ResourceNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice // bütün REST controller-lərdən gələn exception-ları tutur (bax NOTES.md → 6)
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class) // @Valid pozulanda → 400
    public ResponseEntity<?> handleValidationException (MethodArgumentNotValidException ex ){

        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        return ResponseEntity.badRequest()
                .body(errors); // HTTP 400 + {field: message}
    }

    //=====================================

    @ExceptionHandler(ResourceNotFoundException.class) // obyekt tapılmayanda → 404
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
