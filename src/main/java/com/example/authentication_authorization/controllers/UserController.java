package com.example.authentication_authorization.controllers;

import com.example.authentication_authorization.dtos.RequestDto;
import com.example.authentication_authorization.dtos.ResponseDto;
import com.example.authentication_authorization.services.UserServices;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserServices userServices;

    @PostMapping()
    public ResponseEntity<Object> adduser(@RequestBody RequestDto requestDto, @AuthenticationPrincipal Jwt jwt){

        List<String> userGroups = (List<String>) jwt.getClaims().get("user-group");
        if(!userGroups.contains("/ADMIN")){
            return new ResponseEntity<>("ERROR: only admin users are allowed",HttpStatus.UNAUTHORIZED);
        };

        boolean status = userServices.createUser(requestDto);
        if(!status){
            return new ResponseEntity<>("ERROR",HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return ResponseEntity.ok(requestDto);
    }

    @DeleteMapping("/{Id}")
    public ResponseEntity<Object> removeUser(@PathVariable("Id") String userId, @AuthenticationPrincipal Jwt jwt){
        log.info("jwt token; {}",jwt.getClaims().get("user-group"));

        List<String> userGroups = (List<String>) jwt.getClaims().get("user-group");
        if(!userGroups.contains("/ADMIN")){
            return new ResponseEntity<>("ERROR: only admin users are allowed",HttpStatus.UNAUTHORIZED);
        };
        boolean status = userServices.deleteUser(userId);
        if(!status){
            return new ResponseEntity<>("ERROR",HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return ResponseEntity.ok("USER SUCCESSFULLY DELETED...");
    }

    @PutMapping
    public ResponseEntity<Object> updateUser(@RequestBody RequestDto requestDto, @AuthenticationPrincipal Jwt jwt){

        List<String> userGroups = (List<String>) jwt.getClaims().get("user-group");
        if(!userGroups.contains("/ADMIN")){
            return new ResponseEntity<>("ERROR: only admin users are allowed",HttpStatus.UNAUTHORIZED);
        };

        boolean status = userServices.updateUser(requestDto);
        if(!status){
            return new ResponseEntity<>("ERROR",HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return ResponseEntity.ok(requestDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseDto> getUserById(@PathVariable("id") String userId){

        return  ResponseEntity.ok(userServices.getUserById(userId));
    }

    @GetMapping
    public ResponseEntity<List<ResponseDto>> getAllUsers(){
        return ResponseEntity.ok(userServices.getAllUsers());
    }

}
