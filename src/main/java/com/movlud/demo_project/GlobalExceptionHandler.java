package com.movlud.demo_project;

import com.movlud.demo_project.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice // bütün REST controller-lərdən gələn exception-ları tutur (bax NOTES.md → 6)

public class GlobalExceptionHandler { // GlobalExceptionHandler restoranın şikayət masasıdır.

    // 1 =====================================

    @ExceptionHandler(MethodArgumentNotValidException.class) // @Valid pozulanda ishe dushur ve qaytarir→ 400
    public ResponseEntity<Map<String, String>> handleValidationException (MethodArgumentNotValidException ex ){ // ex sanki müştərinin şikayət vərəqidir: içində bütün səhvlər yazılıb.

        Map<String, String> errors = new HashMap<>(); // Boş bir dəftər götürür: solda sahənin adı, sağda səhv mesajı.
        for (FieldError error : ex.getBindingResult().getFieldErrors()) { // getBindingResult() yoxlamanın hesabatıdır, getFieldErrors() isə səhv olan sahələrin siyahısı.
            errors.put(error.getField(), error.getDefaultMessage());
        }

        log.warn("Validation failed: {}", errors); // Menecerin jurnalına yazır: "Diqqət, forma səhv doldurulub"

        return ResponseEntity.badRequest()
                .body(errors); // HTTP 400 + {field: message}
    }

    // 2 =====================================

    @ExceptionHandler(ResourceNotFoundException.class) // obyekt tapılmayanda ishe dushur ve qaytarir→ 404
    public ResponseEntity <Map<String, Object>> handleResourceNotFound (ResourceNotFoundException ex) // ex-in içində sənin yazdığın mətn var: "Product tapılmadı: 99999".
    {
        Map<String,Object> error = new HashMap<>(); // bosh error vereqi
        error.put("status", 404);
        error.put ("error", "Not Found");
        error.put("message", ex.getMessage());

        log.warn("Resource not found: {}", ex.getMessage()); // Jurnala yazır: "Diqqət, kimsə olmayan şeyi istəyib".

        return ResponseEntity.status(404)
                .body(error);
    }

    // 3 =====================================

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class}) // /products/abc və ya səhv JSON → 400
    public ResponseEntity<Map<String, Object>> handleBadRequest(Exception ex) {

        log.warn("Bad request: {}", ex.getMessage()); // təfərrüat log-a, client-ə ümumi mesaj

        Map<String, Object> error = new HashMap<>();
        error.put("status", 400);
        error.put("error", "Bad Request");
        error.put("message", "Invalid request format");

        return ResponseEntity.badRequest().body(error);
    }

    // 4 =====================================

    @ExceptionHandler(NoResourceFoundException.class) // mövcud olmayan URL (məs. /prodcts) → 404
    public ResponseEntity<Map<String, Object>> handleNoResource(NoResourceFoundException ex) {

        log.warn("Endpoint not found: {}", ex.getResourcePath());

        Map<String, Object> error = new HashMap<>();
        error.put("status", 404);
        error.put("error", "Not Found");
        error.put("message", "Endpoint not found");

        return ResponseEntity.status(404).body(error);
    }

    // 5 =====================================

    @ExceptionHandler(Exception.class) // başqa handler-in tutmadığı hər şey → 500
    public ResponseEntity<Map<String, Object>> handleUnexpected(Exception ex) {

        log.error("Unexpected error", ex); // With {} it could be printed as plain text, only the message, without the stack trace.

        Map<String, Object> error = new HashMap<>();
        error.put("status", 500);
        error.put("error", "Internal Server Error");
        error.put("message", "Something went wrong");

        return ResponseEntity.status(500).body(error);
    }

}
