package com.example.authentication_authorization.exceptions;

import lombok.Data;

@Data
public class AuthExceptionResponse {

    private String errorCode;
    private String errorMessage;
}
