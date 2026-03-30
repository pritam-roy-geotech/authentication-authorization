package com.example.authentication_authorization.dtos;

import com.example.authentication_authorization.constants.UserType;
import lombok.Data;

@Data
public class RequestDto {

    private String userId;
    private String firstname;
    private String lastname;
    private Integer age;
    private String email;
    private UserType userType;
}
