package e2e.admin;

import e2e.BaseTest;
import e2e.model.CommandBody;
import e2e.model.ObjectBody;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fills gaps left by AdminUserTests/AdminCommandTests: END_USER role enforcement on
 * delete endpoints, wrong-password checks across all admin endpoints, and pagination.
 */
public class AdminAuthorizationTests extends BaseTest {

    private String operatorSystemId;
    private String endUserSystemId;

    @BeforeEach
    void setUp() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse eu = userApi.createUser(
                new UserRequest(ENDUSER_EMAIL, ENDUSER_PASSWORD, ENDUSER_ROLE, ENDUSER_USERNAME, ENDUSER_AVATAR));
        endUserSystemId = eu.getUserId().getSystemID();
    }

    @Test
    void testDeleteAllObjects_asEndUser_returns403() {
        Response r = adminApi.deleteAllObjectsRaw(endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testDeleteAllCommands_asEndUser_returns403() {
        Response r = adminApi.deleteAllCommandsRaw(endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testDeleteAllObjects_wrongPassword_returns401() {
        Response r = adminApi.deleteAllObjectsRaw(adminSystemId, ADMIN_EMAIL, "WrongPass1!");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testDeleteAllCommands_wrongPassword_returns401() {
        Response r = adminApi.deleteAllCommandsRaw(adminSystemId, ADMIN_EMAIL, "WrongPass1!");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testDeleteAllUsers_wrongPassword_returns401_secondCheck() {
        Response r = adminApi.deleteAllUsersRaw(adminSystemId, ADMIN_EMAIL, "WrongPass1!");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testGetAllUsers_wrongPassword_returns401() {
        // adminApi.getAllUsersRaw() intentionally omits size/page (used for the 410-deprecated
        // test); the paginated form is required to reach the auth check at all.
        Response r = io.restassured.RestAssured.given()
                .queryParam("userSystemID", adminSystemId)
                .queryParam("userEmail", ADMIN_EMAIL)
                .queryParam("userPassword", "WrongPass1!")
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/admin/users");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testGetAllCommands_wrongPassword_returns401() {
        Response r = io.restassured.RestAssured.given()
                .queryParam("userSystemID", adminSystemId)
                .queryParam("userEmail", ADMIN_EMAIL)
                .queryParam("userPassword", "WrongPass1!")
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/admin/commands");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testDeleteAllUsers_nonExistentAdmin_returns401() {
        Response r = adminApi.deleteAllUsersRaw(SYSTEM_ID, "ghost-admin@e2e.test", "GhostPass1!");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testExportAllUsers_pageBeyondAvailableData_returnsEmptyArray() {
        List<UserResponse> page = adminApi.getAllUsers(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 999);
        assertThat(page).isEmpty();
    }

    @Test
    void testExportAllCommands_pageBeyondAvailableData_returnsEmptyArray() {
        List<CommandBody> page = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 999);
        assertThat(page).isEmpty();
    }

    @Test
    void testGetAllUsers_pagination_differentPagesReturnDifferentUsers() {
        List<UserResponse> page0 = adminApi.getAllUsers(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 1, 0);
        List<UserResponse> page1 = adminApi.getAllUsers(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 1, 1);

        assertThat(page0).hasSize(1);
        assertThat(page1).hasSize(1);
        assertThat(page0.get(0).getUserId().getEmail()).isNotEqualTo(page1.get(0).getUserId().getEmail());
    }

    @Test
    void testDeleteAllObjects_removesBoundRelationships() {
        ObjectBody parent = objectApi.createObject(
                ObjectBody.forCreate("ROUTE", "DelRelRoute", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        ObjectBody child = objectApi.createObject(
                ObjectBody.forCreate("BIN", "DelRelBin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        objectApi.bindObjects(parent.getId().getSystemID(), parent.getId().getObjectId(),
                e2e.model.ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        adminApi.deleteAllObjects(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD);

        List<ObjectBody> objects = objectApi.getAllObjects(operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(objects).isEmpty();
    }
}
