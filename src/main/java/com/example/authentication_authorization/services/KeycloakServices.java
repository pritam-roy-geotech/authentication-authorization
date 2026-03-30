package com.example.authentication_authorization.services;

import com.example.authentication_authorization.properties.KeycloakProperties;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.*;
import org.keycloak.representations.idm.*;

import jakarta.ws.rs.core.Response;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor

public class KeycloakServices {


    private final Keycloak keycloak;
    private final KeycloakProperties keycloakProperties;


    private UsersResource users() {
        return keycloak.realm(keycloakProperties.getRealm()).users();
    }

    private GroupsResource groups() {
        return keycloak.realm(keycloakProperties.getRealm()).groups();
    }

    // ------------------------
    // USER METHODS
    // ------------------------

    public String createUser(String username, String email, String firstName, String lastName) {

        UserRepresentation user = new UserRepresentation();
        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEnabled(true);

        Response response = users().create(user);

        if (response.getStatus() == 201) {
            String location = response.getLocation().getPath();
            return location.substring(location.lastIndexOf("/") + 1);
        }

        throw new RuntimeException("User creation failed");
    }

    public UserRepresentation getUserByUsername(String username) {

        List<UserRepresentation> userList = users().search(username);

        if (!userList.isEmpty()) {
            return userList.get(0);
        }

        return null;
    }

    public void updateUser(String userId, String email, String firstName, String lastName) {

        UserResource userResource = users().get(userId);
        UserRepresentation user = userResource.toRepresentation();

        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);

        userResource.update(user);
    }

    public void deleteUser(String userId) {
        users().delete(userId);
    }

    public void setPassword(String userId, String password) {

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false);

        users()
                .get(userId)
                .resetPassword(credential);
    }

    // ------------------------
    // GROUP METHODS
    // ------------------------

    public String createGroup(String groupName) {

        GroupRepresentation group = new GroupRepresentation();
        group.setName(groupName);

        Response response = groups().add(group);

        if (response.getStatus() == 201) {
            String location = response.getLocation().getPath();
            return location.substring(location.lastIndexOf("/") + 1);
        }

        throw new RuntimeException("Group creation failed");
    }

    public List<GroupRepresentation> getGroups() {
        return groups().groups();
    }

    public GroupRepresentation getGroupById(String groupId) {
        return groups().group(groupId).toRepresentation();
    }

    public void updateGroup(String groupId, String newName) {

        GroupResource groupResource = groups().group(groupId);
        GroupRepresentation group = groupResource.toRepresentation();

        group.setName(newName);

        groupResource.update(group);
    }

    public void deleteGroup(String groupId) {
        groups().group(groupId).remove();
    }

    // ------------------------
    // USER-GROUP OPERATIONS
    // ------------------------

    private String getGroupIdByName(String groupName) {

        List<GroupRepresentation> groups = groups().groups();

        return groups.stream()
                .filter(g -> g.getName().equals(groupName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Group not found: " + groupName))
                .getId();
    }

    public void addUserToGroup(String userId, String groupName) {

        String groupId = getGroupIdByName(groupName);

        users()
                .get(userId)
                .joinGroup(groupId);
    }

    public void removeUserFromGroup(String userId, String groupName) {

        String groupId = getGroupIdByName(groupName);

        users()
                .get(userId)
                .leaveGroup(groupId);
    }

    public List<GroupRepresentation> getUserGroups(String userId) {

        return users()
                .get(userId)
                .groups();
    }
}

