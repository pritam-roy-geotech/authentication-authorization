package com.example.authentication_authorization.constants;

public enum UserType {
    ADMIN("ADMIN"),
    USER("USER");

    private final String value;

    UserType(String value){
        this.value =value;
    }

    public String getValue(){
        return value;
    }
}
