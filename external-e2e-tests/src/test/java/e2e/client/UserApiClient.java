package e2e.client;

import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserApiClient {

    public UserResponse createUser(UserRequest req) {
        return given()
                .body(req)
                .when().post("/users")
                .then().statusCode(200)
                .extract().as(UserResponse.class);
    }

    public Response createUserRaw(UserRequest req) {
        return given().body(req).when().post("/users");
    }

    public UserResponse login(String systemId, String email, String password) {
        return given()
                .queryParam("password", password)
                .when().get("/users/login/{systemId}/{email}", systemId, email)
                .then().statusCode(200)
                .extract().as(UserResponse.class);
    }

    public Response loginRaw(String systemId, String email, String password) {
        return given()
                .queryParam("password", password)
                .when().get("/users/login/{systemId}/{email}", systemId, email);
    }

    public void updateUser(String systemId, String email, String password, UserRequest update) {
        given()
                .queryParam("password", password)
                .body(update)
                .when().put("/users/{systemId}/{email}", systemId, email)
                .then().statusCode(200);
    }

    public Response updateUserRaw(String systemId, String email, String password, UserRequest update) {
        return given()
                .queryParam("password", password)
                .body(update)
                .when().put("/users/{systemId}/{email}", systemId, email);
    }
}
