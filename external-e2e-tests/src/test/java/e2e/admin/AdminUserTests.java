package e2e.admin;

import e2e.BaseTest;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

import java.util.List;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class AdminUserTests extends BaseTest {

    private String operatorSystemId;
    private String endUserSystemId;

    @BeforeEach
    void setUpNonAdminUsers() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse eu = userApi.createUser(
                new UserRequest(ENDUSER_EMAIL, ENDUSER_PASSWORD, ENDUSER_ROLE, ENDUSER_USERNAME, ENDUSER_AVATAR));
        endUserSystemId = eu.getUserId().getSystemID();
    }

    @Test
    void testDeleteAllUsers_asAdmin_returns200() {
        // Admin exists from BaseTest — delete should succeed
        Response r = given()
                .queryParam("userSystemID", adminSystemId)
                .queryParam("userEmail", ADMIN_EMAIL)
                .queryParam("userPassword", ADMIN_PASSWORD)
                .when().delete("/admin/users");
        assertThat(r.statusCode()).isEqualTo(200);
        // Reset so teardown can still run
        adminSystemId = null;
    }

    @Test
    void testDeleteAllUsers_asOperator_returns403() {
        Response r = given()
                .queryParam("userSystemID", operatorSystemId)
                .queryParam("userEmail", OPERATOR_EMAIL)
                .queryParam("userPassword", OPERATOR_PASSWORD)
                .when().delete("/admin/users");
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testDeleteAllUsers_asEndUser_returns403() {
        Response r = given()
                .queryParam("userSystemID", endUserSystemId)
                .queryParam("userEmail", ENDUSER_EMAIL)
                .queryParam("userPassword", ENDUSER_PASSWORD)
                .when().delete("/admin/users");
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testDeleteAllUsers_wrongPassword_returns401() {
        Response r = given()
                .queryParam("userSystemID", adminSystemId)
                .queryParam("userEmail", ADMIN_EMAIL)
                .queryParam("userPassword", "WrongPass9!")
                .when().delete("/admin/users");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testGetAllUsers_asAdmin_returnsAllUsers() {
        // At this point: admin + operator + enduser = 3 minimum
        List<UserResponse> users = adminApi.getAllUsers(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);

        assertThat(users).hasSizeGreaterThanOrEqualTo(3);
        assertThat(users).extracting(u -> u.getUserId().getEmail())
                .contains(ADMIN_EMAIL, OPERATOR_EMAIL, ENDUSER_EMAIL);
    }

    @Test
    void testGetAllUsers_withoutSizeAndPage_returns410() {
        Response r = adminApi.getAllUsersRaw(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(410);
    }

    @Test
    void testGetAllUsers_respectsPageSize() {
        // We already have admin + operator + enduser = 3 users, request page size 1
        List<UserResponse> page = adminApi.getAllUsers(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 1, 0);
        assertThat(page).hasSize(1);
    }

    @Test
    void testGetAllUsers_asOperator_returns403() {
        Response r = given()
                .queryParam("userSystemID", operatorSystemId)
                .queryParam("userEmail", OPERATOR_EMAIL)
                .queryParam("userPassword", OPERATOR_PASSWORD)
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/admin/users");
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testGetAllUsers_asEndUser_returns403() {
        Response r = given()
                .queryParam("userSystemID", endUserSystemId)
                .queryParam("userEmail", ENDUSER_EMAIL)
                .queryParam("userPassword", ENDUSER_PASSWORD)
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/admin/users");
        assertThat(r.statusCode()).isEqualTo(403);
    }
}
