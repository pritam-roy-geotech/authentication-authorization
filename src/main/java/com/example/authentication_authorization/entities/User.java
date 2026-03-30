package com.example.authentication_authorization.entities;

import com.example.authentication_authorization.constants.UserType;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @Column(nullable = false)
    private String userId;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, length = 150)
    private String firstName;

    @Column(nullable = false, length = 150)
    private String lastName;

    @Column(nullable = false, length = 150)
    private int age;

    @Transient
    private UserType userType;

    @Column(nullable = false, length = 8)
    private String stringUserType;

    @Column(nullable = false, length = 150)
    private String email;

    @Version
    private Long version;

    @PrePersist
    private void populateField() {
        if (this.firstName != null && this.lastName != null) {
            this.fullName = this.firstName + " " + this.lastName;
        }

        if (this.userType != null) {
            switch (userType) {
                case UserType.ADMIN:
                    stringUserType = "ADMIN";
                    break;
                case UserType.USER:
                    stringUserType = "USER";
                    break;
            }
        }
    }

    @PostLoad
    private void convertUserTypeEnumToString() {
        if (this.stringUserType != null) {
            switch (stringUserType) {
                case "ADMIN":
                    userType = UserType.ADMIN;
                    break;
                case "USER":
                    userType = UserType.USER;
                    break;
            }
        }
    }


    @PreUpdate
    private void convertStringUserTypeToEnumOnUpdate() {
        if (this.userType != null) {
            switch (userType) {
                case UserType.ADMIN:
                    stringUserType = "ADMIN";
                    break;
                case UserType.USER:
                    stringUserType = "USER";
                    break;
            }
        }
    }


}
