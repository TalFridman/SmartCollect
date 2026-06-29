package e2e.client;

import e2e.model.CommandBody;
import io.restassured.response.Response;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;

public class CommandApiClient {

    public List<CommandBody> invokeCommand(CommandBody req, String userPassword) {
        return Arrays.asList(
                given()
                        .queryParam("userPassword", userPassword)
                        .body(req)
                        .when().post("/commands")
                        .then().statusCode(200)
                        .extract().as(CommandBody[].class));
    }

    public Response invokeCommandRaw(CommandBody req, String userPassword) {
        return given()
                .queryParam("userPassword", userPassword)
                .body(req)
                .when().post("/commands");
    }
}
