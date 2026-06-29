package e2e;

import e2e.client.AdminApiClient;
import e2e.client.CommandApiClient;
import e2e.client.ObjectApiClient;
import e2e.client.UserApiClient;
import e2e.model.UserRequest;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import static e2e.TestConstants.*;
import static io.restassured.RestAssured.given;

public abstract class BaseTest {

    protected UserApiClient    userApi;
    protected ObjectApiClient  objectApi;
    protected CommandApiClient commandApi;
    protected AdminApiClient   adminApi;

    protected String adminSystemId;

    @BeforeAll
    static void configureRestAssured() {
        RestAssured.baseURI  = BASE_URL;
        RestAssured.basePath = BASE_PATH;
        RestAssured.requestSpecification = new RequestSpecBuilder()
                .addHeader(API_VERSION_HEADER, API_VERSION)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    @BeforeEach
    void baseSetUp() {
        userApi    = new UserApiClient();
        objectApi  = new ObjectApiClient();
        commandApi = new CommandApiClient();
        adminApi   = new AdminApiClient();

        UserRequest adminReq = new UserRequest(
                ADMIN_EMAIL, ADMIN_PASSWORD, ADMIN_ROLE, ADMIN_USERNAME, ADMIN_AVATAR);
        Response createResp = given().body(adminReq).post("/users");

        if (createResp.statusCode() == 200) {
            adminSystemId = createResp.jsonPath().getString("userId.systemID");
        } else {
            // Admin already exists (prior test crash) — confirm it is reachable
            adminSystemId = SYSTEM_ID;
            given()
                .queryParam("password", ADMIN_PASSWORD)
                .get("/users/login/" + adminSystemId + "/" + ADMIN_EMAIL)
                .then().statusCode(200);
        }
    }

    @AfterEach
    void baseTearDown() {
        if (adminSystemId == null) return;
        // FK-safe order: commands → objects → users
        try { adminApi.deleteAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD); } catch (Exception ignored) {}
        try { adminApi.deleteAllObjects(adminSystemId,  ADMIN_EMAIL, ADMIN_PASSWORD); } catch (Exception ignored) {}
        try { adminApi.deleteAllUsers(adminSystemId,    ADMIN_EMAIL, ADMIN_PASSWORD); } catch (Exception ignored) {}
        adminSystemId = null;
    }
}
