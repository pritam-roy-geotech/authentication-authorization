package com.example.authentication_authorization.utility;

public class UserUtility {

    public static String getUsername(String firstName, String lastname, String email){
        if(firstName == null && lastname == null && firstName.isEmpty() && lastname.isEmpty() && email!= null && !email.isEmpty()){
            throw new RuntimeException("ERROR: need to give first and last name to generate username");
        }
        return email;
    }
}
