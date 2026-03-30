package com.example.authentication_authorization.dtos;

import com.example.authentication_authorization.constants.UserType;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class ResponseDto {
    private String userId;
    private String fullName;
    private String firstname;
    private String lastname;
    private Integer age;
    private UserType userType;
}
