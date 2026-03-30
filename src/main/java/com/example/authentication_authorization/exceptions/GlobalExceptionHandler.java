package com.example.authentication_authorization.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthExceptions.class)
    public ResponseEntity<AuthExceptionResponse> handleAuthExceptions(AuthExceptions ex) {
        AuthExceptionResponse response = new AuthExceptionResponse();
        response.setErrorCode(ex.errorCode != null ? ex.errorCode : "AUTH_ERROR");
        response.setErrorMessage(ex.errorMessage != null ? ex.errorMessage : "Authentication/Authorization error");
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<AuthExceptionResponse> handleGenericException(Exception ex) {
        AuthExceptionResponse response = new AuthExceptionResponse();
        response.setErrorCode("GENERIC_ERROR");
        response.setErrorMessage(ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

