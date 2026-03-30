package com.example.authentication_authorization.services;

import com.example.authentication_authorization.dtos.RequestDto;
import com.example.authentication_authorization.dtos.ResponseDto;
import com.example.authentication_authorization.repositories.UserRepo;
import com.example.authentication_authorization.utility.UserUtility;
import com.example.authentication_authorization.entities.User;
import com.example.authentication_authorization.services.KeycloakServices;
import net.bytebuddy.pool.TypePool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class UserServicesTest {
    @Mock
    private UserRepo userRepo;
    @Mock
    private KeycloakServices keycloakServices;
    @InjectMocks
    private UserServices userServices;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateUserSuccess() {
        RequestDto requestDto = mock(RequestDto.class);
        when(requestDto.getFirstname()).thenReturn("John");
        when(requestDto.getLastname()).thenReturn("Doe");
        when(requestDto.getUserType()).thenReturn(mock(com.example.authentication_authorization.constants.UserType.class));
        when(requestDto.getEmail()).thenReturn("john.doe@example.com");
        when(userRepo.findByEmail(anyString())).thenReturn(Optional.empty());
        when(keycloakServices.createUser(anyString(), anyString(), anyString(), anyString())).thenReturn("keycloakId");
        doNothing().when(keycloakServices).addUserToGroup(anyString(), anyString());
        when(userRepo.save(any(User.class))).thenReturn(mock(User.class));
        boolean result = userServices.createUser(requestDto);
        assertTrue(result);
    }

    @Test
    void testCreateUserMissingFields() {
        RequestDto requestDto = mock(RequestDto.class);
        when(requestDto.getFirstname()).thenReturn(null);
        when(requestDto.getLastname()).thenReturn(null);
        when(requestDto.getUserType()).thenReturn(null);
        boolean result = userServices.createUser(requestDto);
        assertFalse(result);
    }

    @Test
    void testUpdateUserSuccess() {
        RequestDto requestDto = mock(RequestDto.class);
        when(requestDto.getUserId()).thenReturn("userId");
        when(userRepo.findById(anyString())).thenReturn(Optional.of(mock(User.class)));
        doNothing().when(keycloakServices).updateUser(anyString(), anyString(), anyString(), anyString());
        doNothing().when(keycloakServices).removeUserFromGroup(anyString(), anyString());
        boolean result = userServices.updateUser(requestDto);
        assertTrue(result);
    }

    @Test
    void testUpdateUserMissingId() {
        RequestDto requestDto = mock(RequestDto.class);
        when(requestDto.getUserId()).thenReturn(null);
        boolean result = userServices.updateUser(requestDto);
        assertFalse(result);
    }

    @Test
    void testUpdateUserNotFound() {
        RequestDto requestDto = mock(RequestDto.class);
        when(requestDto.getUserId()).thenReturn("userId");
        when(userRepo.findById(anyString())).thenReturn(Optional.empty());
        boolean result = userServices.updateUser(requestDto);
        assertFalse(result);
    }


    @Test
    void testDeleteUserSuccess() {
        String userId = "userId";
        when(userRepo.findById(anyString())).thenReturn(Optional.of(mock(User.class)));
        doNothing().when(keycloakServices).deleteUser(anyString());
        doNothing().when(userRepo).delete(any(User.class));
        boolean result = userServices.deleteUser(userId);
        assertTrue(result);
    }

    @Test
    void testDeleteUserNotFound() {
        String userId = "userId";
        doThrow(new RuntimeException()).when(keycloakServices).deleteUser(anyString());
        boolean result = userServices.deleteUser(userId);
        assertFalse(result);

    }

    @Test
    void testDeleteUserMissingFields() {
        boolean result = userServices.deleteUser("");
        assertFalse(result);
    }

    @Test
    void testGetAllUsersSuccess(){
        when(userRepo.findAll()).thenReturn(List.of(mock(User.class)));
        List<ResponseDto> result = userServices.getAllUsers();
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertNotNull(result.getFirst());

    }

    @Test
    void testGetUserByIdSuccess(){
        User user = new User();
        user.setUserId("userId");
        when(userRepo.findById("userId")).thenReturn(Optional.of(user));
        ResponseDto result = userServices.getUserById("userId");
        assertTrue(result.getUserId().equals("userId"));

    }
    @Test
    void testGetUserByIdEmptyUserId(){

        assertThrows(RuntimeException.class,()-> userServices.getUserById(""));
    }

    @Test
    void testGetUserByIdUserNotFound(){

        when(userRepo.findById("userId")).thenReturn(Optional.empty());
       assertThrows(RuntimeException.class,()-> userServices.getUserById("userId"));


    }
}

