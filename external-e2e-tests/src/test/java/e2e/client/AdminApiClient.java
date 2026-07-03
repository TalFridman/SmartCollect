package e2e.client;

import e2e.model.CommandBody;
import e2e.model.UserResponse;
import io.restassured.response.Response;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;

public class AdminApiClient {

    public void deleteAllUsers(String systemId, String email, String password) {
        given()
                .queryParam("userSystemID", systemId)
                .queryParam("userEmail", email)
                .queryParam("userPassword", password)
                .when().delete("/admin/users")
                .then().statusCode(200);
    }

    public Response deleteAllUsersRaw(String systemId, String email, String password) {
        return given()
                .queryParam("userSystemID", systemId)
                .queryParam("userEmail", email)
                .queryParam("userPassword", password)
                .when().delete("/admin/users");
    }

    public void deleteAllObjects(String systemId, String email, String password) {
        given()
                .queryParam("userSystemID", systemId)
                .queryParam("userEmail", email)
                .queryParam("userPassword", password)
                .when().delete("/admin/objects")
                .then().statusCode(200);
    }

    public Response deleteAllObjectsRaw(String systemId, String email, String password) {
        return given()
                .queryParam("userSystemID", systemId)
                .queryParam("userEmail", email)
                .queryParam("userPassword", password)
                .when().delete("/admin/objects");
    }

    public void deleteAllCommands(String systemId, String email, String password) {
        given()
                .queryParam("userSystemID", systemId)
                .queryParam("userEmail", email)
                .queryParam("userPassword", password)
                .when().delete("/admin/commands")
                .then().statusCode(200);
    }

    public Response deleteAllCommandsRaw(String systemId, String email, String password) {
        return given()
                .queryParam("userSystemID", systemId)
                .queryParam("userEmail", email)
                .queryParam("userPassword", password)
                .when().delete("/admin/commands");
    }

    public List<UserResponse> getAllUsers(String systemId, String email, String password,
                                         int size, int page) {
        return Arrays.asList(
                given()
                        .queryParam("userSystemID", systemId)
                        .queryParam("userEmail", email)
                        .queryParam("userPassword", password)
                        .queryParam("size", size)
                        .queryParam("page", page)
                        .when().get("/admin/users")
                        .then().statusCode(200)
                        .extract().as(UserResponse[].class));
    }

    public Response getAllUsersRaw(String systemId, String email, String password) {
        return given()
                .queryParam("userSystemID", systemId)
                .queryParam("userEmail", email)
                .queryParam("userPassword", password)
                .when().get("/admin/users");
    }

    public List<CommandBody> getAllCommands(String systemId, String email, String password,
                                           int size, int page) {
        return Arrays.asList(
                given()
                        .queryParam("userSystemID", systemId)
                        .queryParam("userEmail", email)
                        .queryParam("userPassword", password)
                        .queryParam("size", size)
                        .queryParam("page", page)
                        .when().get("/admin/commands")
                        .then().statusCode(200)
                        .extract().as(CommandBody[].class));
    }

    public Response getAllCommandsRaw(String systemId, String email, String password) {
        return given()
                .queryParam("userSystemID", systemId)
                .queryParam("userEmail", email)
                .queryParam("userPassword", password)
                .when().get("/admin/commands");
    }
}
