//package com.example.authentication_authorization.controllers;
//
//import com.example.authentication_authorization.dtos.RequestDto;
//import com.example.authentication_authorization.dtos.ResponseDto;
//import com.example.authentication_authorization.services.UserServices;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//
//
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.http.MediaType;
//import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//import java.util.List;
//import static org.mockito.Mockito.*;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(UserController.class)
//@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
//class UserControllerTest {
//    @MockBean
//    private UserServices userServices;
//    @Mock
//    private Jwt jwt;
//    private MockMvc mockMvc;
//    @InjectMocks
//    private UserController userController;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
//    }
//
//    @Test
//    void testAddUser_AdminSuccess() throws Exception {
//        RequestDto requestDto = new RequestDto();
//        when(jwt.getClaims()).thenReturn(java.util.Map.of("user-group", List.of("/ADMIN")));
//        when(userServices.createUser(any(RequestDto.class))).thenReturn(true);
//        mockMvc.perform(post("/api/v1/users")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content("{}")
//                .requestAttr("jwt", jwt))
//                .andExpect(status().isOk());
//    }
//
//    @Test
//    void testAddUser_NotAdmin() throws Exception {
//        when(jwt.getClaims()).thenReturn(java.util.Map.of("user-group", List.of("/USER")));
//        mockMvc.perform(post("/api/v1/users")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content("{}")
//                .requestAttr("jwt", jwt))
//                .andExpect(status().isUnauthorized());
//    }
//
//    @Test
//    void testRemoveUser_AdminSuccess() throws Exception {
//        when(jwt.getClaims()).thenReturn(java.util.Map.of("user-group", List.of("/ADMIN")));
//        when(userServices.deleteUser(anyString())).thenReturn(true);
//        mockMvc.perform(delete("/api/v1/users/123")
//                .requestAttr("jwt", jwt))
//                .andExpect(status().isOk());
//    }
//
//    @Test
//    void testRemoveUser_NotAdmin() throws Exception {
//        when(jwt.getClaims()).thenReturn(java.util.Map.of("user-group", List.of("/USER")));
//        mockMvc.perform(delete("/api/v1/users/123")
//                .requestAttr("jwt", jwt))
//                .andExpect(status().isUnauthorized());
//    }
//
//    @Test
//    void testUpdateUser_AdminSuccess() throws Exception {
//        when(jwt.getClaims()).thenReturn(java.util.Map.of("user-group", List.of("/ADMIN")));
//        when(userServices.updateUser(any(RequestDto.class))).thenReturn(true);
//        mockMvc.perform(put("/api/v1/users")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content("{}")
//                .requestAttr("jwt", jwt))
//                .andExpect(status().isOk());
//    }
//
//    @Test
//    void testUpdateUser_NotAdmin() throws Exception {
//        when(jwt.getClaims()).thenReturn(java.util.Map.of("user-group", List.of("/USER")));
//        mockMvc.perform(put("/api/v1/users")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content("{}")
//                .requestAttr("jwt", jwt))
//                .andExpect(status().isUnauthorized());
//    }
//
//    @Test
//    void testGetUserById() throws Exception {
//        ResponseDto responseDto = new ResponseDto("id", "first", "last", "email", 25, com.example.authentication_authorization.constants.UserType.ADMIN);
//        when(userServices.getUserById(anyString())).thenReturn(responseDto);
//        mockMvc.perform(get("/api/v1/users/123"))
//                .andExpect(status().isOk());
//    }
//
//    @Test
//    void testGetUserById_ThrowsAuthException() throws Exception {
//        when(userServices.getUserById(anyString())).thenThrow(new com.example.authentication_authorization.exceptions.AuthExceptions());
//        mockMvc.perform(get("/api/v1/users/123"))
//                .andExpect(status().isInternalServerError()); // Adjust if you have custom exception handler
//    }
//
//    @Test
//    void testAddUser_InvalidInput() throws Exception {
//        when(jwt.getClaims()).thenReturn(java.util.Map.of("user-group", List.of("/ADMIN")));
//        when(userServices.createUser(any(RequestDto.class))).thenThrow(new com.example.authentication_authorization.exceptions.AuthExceptions());
//        mockMvc.perform(post("/api/v1/users")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content("{}")
//                .requestAttr("jwt", jwt))
//                .andExpect(status().isInternalServerError()); // Adjust if you have custom exception handler
//    }
//
//    @Test
//    void testGetAllUsers() throws Exception {
//        ResponseDto responseDto = new ResponseDto("id", "first", "last", "email", 25, com.example.authentication_authorization.constants.UserType.ADMIN);
//        when(userServices.getAllUsers()).thenReturn(List.of(responseDto));
//        mockMvc.perform(get("/api/v1/users"))
//                .andExpect(status().isOk());
//    }
//}
