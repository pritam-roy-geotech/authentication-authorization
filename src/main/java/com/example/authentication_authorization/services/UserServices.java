package com.example.authentication_authorization.services;

import com.example.authentication_authorization.dtos.RequestDto;
import com.example.authentication_authorization.dtos.ResponseDto;
import com.example.authentication_authorization.entities.User;
import com.example.authentication_authorization.repositories.UserRepo;
import com.example.authentication_authorization.utility.UserUtility;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServices {

    private final  UserRepo userRepo;
    private final KeycloakServices keycloakServices;


    public boolean createUser(RequestDto requestDto){

        if((requestDto.getFirstname()==null && requestDto.getLastname()==null) && requestDto.getUserType() ==null){
            log.error("Either first name or last name and user type should be present in the request...");
            return false;
        }
        Optional<User> user = userRepo.findByEmail(requestDto.getEmail());
//        if(user.isPresent()){
//
//        }

        try{
            //creating keycloak user
            String keycloakUserId = keycloakServices.createUser(UserUtility.getUsername(requestDto.getFirstname(),requestDto.getLastname(),requestDto.getEmail()), requestDto.getEmail(), requestDto.getFirstname(), requestDto.getLastname());
            keycloakServices.addUserToGroup(keycloakUserId, requestDto.getUserType().getValue());
            createDbUser(requestDto, keycloakUserId);

            return true;
        } catch (Exception e) {
            log.error("error creating user with details: {}",requestDto);
            log.error("error: {}",e);
            return false;
        }


    }

    @Transactional
    private void createDbUser(RequestDto requestDto, String keycloakUserId){

        try{
            //creating user in custom db
            User user = new User();
            user.setUserId(keycloakUserId);
            user.setFirstName(requestDto.getFirstname());
            user.setLastName(requestDto.getLastname());
            user.setAge(requestDto.getAge());
            user.setUserType(requestDto.getUserType());
            user.setEmail(requestDto.getEmail());
            userRepo.save(user);
        }catch (Exception e) {
            throw new RuntimeException("ERROR: issue while creating user in local db");
        }


    }

    public boolean updateUser(RequestDto requestDto){
        if(requestDto.getUserId()==null){
            log.error("cannot update user without userId, please provide the user id in request...");
            return false;
        }
        Optional<User> optionalUser = userRepo.findById(requestDto.getUserId());

        if (optionalUser.isEmpty()){
            log.error("cannot find user with userId: {}",requestDto.getUserId());
            return false;
        }

        try{
            keycloakServices.updateUser(requestDto.getUserId(), requestDto.getEmail(), requestDto.getFirstname(), requestDto.getLastname());
            if(requestDto.getUserType() != null){
                keycloakServices.removeUserFromGroup(requestDto.getUserId(), requestDto.getUserType().getValue());
            }
           updateDbUser(requestDto,optionalUser.get());
            return true;
        } catch (Exception e) {
            log.error("error updating user with id: {}",requestDto.getUserId());
            log.error("error :{}",e);
            return false;

        }
    }

    @Transactional
    private void updateDbUser(RequestDto requestDto, User user){
        try{
            user.setFirstName(requestDto.getFirstname() != null && !requestDto.getFirstname().isEmpty()? requestDto.getFirstname() : user.getFirstName());
            user.setLastName(requestDto.getLastname() != null && !requestDto.getLastname().isEmpty()? requestDto.getLastname() : user.getLastName());
            user.setAge(requestDto.getAge() != null ? requestDto.getAge() : user.getAge());
            user.setEmail(requestDto.getEmail()!= null && !requestDto.getEmail().isEmpty() ? requestDto.getEmail() : user.getEmail());
            user.setUserType(requestDto.getUserType()!= null ? requestDto.getUserType():user.getUserType());
            userRepo.save(user);
        }catch (Exception e){
            throw new RuntimeException("ERROR: issue while updating user in local db");
        }
    }


    public boolean deleteUser(String userid){
        if(userid.isEmpty()){
            log.error("user id is needed to delete user");
            return false;

        }

        try{
            keycloakServices.deleteUser(userid);
           deleteDbUser(userid);
            return true;
        }catch (Exception e){
            log.error("error occurred while deleting user with id: {}",userid);
            log.error("error : {}",e);
            return false;
        }
    }

    @Transactional
    private void deleteDbUser(String userId){
        userRepo.deleteById(userId);
    }

    public List<ResponseDto> getAllUsers(){
        return userRepo.findAll().stream().map(this::convertUserEntityToDto).toList();
    }

    public ResponseDto getUserById(String userid){
        if(userid.isEmpty()){
            log.error("user id is required to get user details...");
            throw new RuntimeException("error getting user details as no user id is provided...");
        }

        Optional<User> optionalUser = userRepo.findById(userid);
        if (optionalUser.isEmpty()){
            log.error("no user found with user id: {}", userid);
            throw new RuntimeException("no user found with user id: "+userid+" ...");
        }

        return convertUserEntityToDto(optionalUser.get());
    }

    private ResponseDto convertUserEntityToDto(User user){
        return ResponseDto.builder().userId(user.getUserId())
                .firstname(user.getFirstName())
                .lastname(user.getLastName())
                .fullName(user.getFullName())
                .age(user.getAge())
                .userType(user.getUserType())
                .build();
    }
}
