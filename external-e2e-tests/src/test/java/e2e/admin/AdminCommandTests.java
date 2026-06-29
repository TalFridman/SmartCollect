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
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class AdminCommandTests extends BaseTest {

    private String operatorSystemId;
    private String endUserSystemId;
    private ObjectBody testObject;

    @BeforeEach
    void setUpUsers() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse eu = userApi.createUser(
                new UserRequest(ENDUSER_EMAIL, ENDUSER_PASSWORD, ENDUSER_ROLE, ENDUSER_USERNAME, ENDUSER_AVATAR));
        endUserSystemId = eu.getUserId().getSystemID();

        testObject = objectApi.createObject(
                ObjectBody.forCreate("BIN", "AdminTestBin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    @Test
    void testDeleteAllCommands_asAdmin_succeeds() {
        commandApi.invokeCommand(
                CommandBody.forInvoke("test_cmd", endUserSystemId, ENDUSER_EMAIL,
                        testObject.getId().getSystemID(), testObject.getId().getObjectId(), null),
                ENDUSER_PASSWORD);

        adminApi.deleteAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD);

        List<CommandBody> history = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);
        assertThat(history).isEmpty();
    }

    @Test
    void testDeleteAllCommands_asOperator_returns403() {
        Response r = given()
                .queryParam("userSystemID", operatorSystemId)
                .queryParam("userEmail", OPERATOR_EMAIL)
                .queryParam("userPassword", OPERATOR_PASSWORD)
                .when().delete("/admin/commands");
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testDeleteAllObjects_asAdmin_succeeds() {
        adminApi.deleteAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD);
        adminApi.deleteAllObjects(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD);

        List<ObjectBody> objects = objectApi.getAllObjects(operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(objects).isEmpty();
    }

    @Test
    void testDeleteAllObjects_asOperator_returns403() {
        Response r = given()
                .queryParam("userSystemID", operatorSystemId)
                .queryParam("userEmail", OPERATOR_EMAIL)
                .queryParam("userPassword", OPERATOR_PASSWORD)
                .when().delete("/admin/objects");
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testGetAllCommands_asAdmin_returnsAllCommands() {
        commandApi.invokeCommand(
                CommandBody.forInvoke("cmd_one", endUserSystemId, ENDUSER_EMAIL,
                        testObject.getId().getSystemID(), testObject.getId().getObjectId(), null),
                ENDUSER_PASSWORD);
        commandApi.invokeCommand(
                CommandBody.forInvoke("cmd_two", endUserSystemId, ENDUSER_EMAIL,
                        testObject.getId().getSystemID(), testObject.getId().getObjectId(), null),
                ENDUSER_PASSWORD);

        List<CommandBody> history = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);

        assertThat(history).hasSizeGreaterThanOrEqualTo(2);
        assertThat(history).extracting(CommandBody::getCommand).contains("cmd_one", "cmd_two");
    }

    @Test
    void testGetAllCommands_withoutSizeAndPage_returns410() {
        Response r = adminApi.getAllCommandsRaw(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(410);
    }

    @Test
    void testGetAllCommands_respectsPageSize() {
        for (int i = 0; i < 3; i++) {
            commandApi.invokeCommand(
                    CommandBody.forInvoke("page_cmd_" + i, endUserSystemId, ENDUSER_EMAIL,
                            testObject.getId().getSystemID(), testObject.getId().getObjectId(), null),
                    ENDUSER_PASSWORD);
        }

        List<CommandBody> page = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 1, 0);
        assertThat(page).hasSize(1);
    }

    @Test
    void testGetAllCommands_asOperator_returns403() {
        Response r = given()
                .queryParam("userSystemID", operatorSystemId)
                .queryParam("userEmail", OPERATOR_EMAIL)
                .queryParam("userPassword", OPERATOR_PASSWORD)
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/admin/commands");
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testGetAllCommands_asEndUser_returns403() {
        Response r = given()
                .queryParam("userSystemID", endUserSystemId)
                .queryParam("userEmail", ENDUSER_EMAIL)
                .queryParam("userPassword", ENDUSER_PASSWORD)
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/admin/commands");
        assertThat(r.statusCode()).isEqualTo(403);
    }
}
