package com.example.authentication_authorization.services;

import com.example.authentication_authorization.properties.KeycloakProperties;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.admin.client.resource.GroupsResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.UserRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import jakarta.ws.rs.core.Response;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KeycloakServicesTest {
    @Mock
    private Keycloak keycloak;
    @Mock
    private KeycloakProperties keycloakProperties;
    @InjectMocks
    private KeycloakServices keycloakServices;

    @Mock
    private UsersResource usersResource;
    @Mock
    private GroupsResource groupsResource;
    @Mock
    private UserResource userResource;
    @Mock
    private Response response;
    @Mock
    private UserRepresentation userRepresentation;

    @BeforeEach
    void setUp() {

        when(keycloak.realm(anyString())).thenReturn(mock(org.keycloak.admin.client.resource.RealmResource.class));
    }

    @Test
    void testCreateUserSuccess() {
        when(keycloakProperties.getRealm()).thenReturn("realm");
        when(keycloak.realm(anyString()).users()).thenReturn(usersResource);
        when(usersResource.create(any(UserRepresentation.class))).thenReturn(response);
        when(response.getStatus()).thenReturn(201);
        when(response.getLocation()).thenReturn(java.net.URI.create("/users/keycloakId"));
        // ...simulate usersResource and realmResource...
        // This test would need further setup for full integration
        // For now, just check exception handling
        assertTrue(keycloakServices.createUser("username", "email", "first", "last").equals("keycloakId"));
    }

    @Test
    void testGetUserByUsernameFound() {
        when(keycloakProperties.getRealm()).thenReturn("realm");
        when(keycloak.realm(anyString()).users()).thenReturn(usersResource);
        when(usersResource.search(anyString())).thenReturn(List.of(userRepresentation));
        // ...simulate usersResource and realmResource...
        assertTrue(keycloakServices.getUserByUsername("username") instanceof UserRepresentation);
    }

    @Test
    void testUpdateUser() {
        when(keycloakProperties.getRealm()).thenReturn("realm");
        when(keycloak.realm(anyString()).users()).thenReturn(usersResource);
        when(usersResource.get(anyString())).thenReturn(userResource);
        when(userResource.toRepresentation()).thenReturn(userRepresentation);
        doNothing().when(userResource).update(any(UserRepresentation.class));
        // ...simulate usersResource and realmResource...
        assertDoesNotThrow(() -> keycloakServices.updateUser("userId", "email", "first", "last"));
    }

    @Test
    void testDeleteUser() {
        when(keycloakProperties.getRealm()).thenReturn("realm");
        when(keycloak.realm(anyString()).users()).thenReturn(usersResource);
        when(usersResource.delete(anyString())).thenReturn(mock(Response.class ));
        // ...simulate usersResource and realmResource...
        assertDoesNotThrow(() -> keycloakServices.deleteUser("userId"));
    }

    @Test
    void testSetPassword() {
        when(keycloakProperties.getRealm()).thenReturn("realm");
        when(keycloak.realm(anyString()).users()).thenReturn(usersResource);
        when(usersResource.get(anyString())).thenReturn(userResource);
        doNothing().when(userResource).resetPassword(any(CredentialRepresentation.class));
        // ...simulate usersResource and realmResource...
        assertDoesNotThrow(() -> keycloakServices.setPassword("userId", "password"));
    }
}

