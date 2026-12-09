package com.flashsalex.payment.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestControllerAdvice
public class PaymentExceptionHandler {
    @ExceptionHandler(PaymentNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> notFound(PaymentNotFoundException ex) {
        return Map.of("error", "PAYMENT_NOT_FOUND", "message", ex.getMessage());
    }
}
