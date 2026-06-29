package e2e.commands;

import e2e.BaseTest;
import e2e.model.CommandBody;
import e2e.model.ObjectBody;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class CommandValidationTests extends BaseTest {

    private String operatorSystemId;
    private String endUserSystemId;
    private ObjectBody activeObject;
    private ObjectBody inactiveObject;

    @BeforeEach
    void setUpForValidation() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse eu = userApi.createUser(
                new UserRequest(ENDUSER_EMAIL, ENDUSER_PASSWORD, ENDUSER_ROLE, ENDUSER_USERNAME, ENDUSER_AVATAR));
        endUserSystemId = eu.getUserId().getSystemID();

        activeObject = objectApi.createObject(
                ObjectBody.forCreate("BIN", "ActiveTarget", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        inactiveObject = objectApi.createObject(
                ObjectBody.forCreate("BIN", "InactiveTarget", "INACTIVE", false, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    @Test
    void testInvoke_nullCommandName_returns400() {
        CommandBody req = CommandBody.forInvoke(null, endUserSystemId, ENDUSER_EMAIL,
                activeObject.getId().getSystemID(), activeObject.getId().getObjectId(), null);
        assertThat(commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testInvoke_blankCommandName_returns400() {
        CommandBody req = CommandBody.forInvoke("   ", endUserSystemId, ENDUSER_EMAIL,
                activeObject.getId().getSystemID(), activeObject.getId().getObjectId(), null);
        assertThat(commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testInvoke_nullTargetObject_returns400() {
        CommandBody req = new CommandBody();
        req.setCommand("activate");
        req.setInvokedBy(e2e.model.UserRef.of(endUserSystemId, ENDUSER_EMAIL));
        // targetObject intentionally null
        assertThat(commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testInvoke_nullInvokedBy_returns400() {
        CommandBody req = new CommandBody();
        req.setCommand("activate");
        req.setTargetObject(e2e.model.TargetObject.of(activeObject.getId().getSystemID(), activeObject.getId().getObjectId()));
        // invokedBy intentionally null
        assertThat(commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testInvoke_nonExistentTarget_returns404() {
        CommandBody req = CommandBody.forInvoke("activate", endUserSystemId, ENDUSER_EMAIL,
                SYSTEM_ID, "nonexistent-object-99999", null);
        assertThat(commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD).statusCode()).isEqualTo(404);
    }

    @Test
    void testInvoke_inactiveTarget_returns404() {
        CommandBody req = CommandBody.forInvoke("activate", endUserSystemId, ENDUSER_EMAIL,
                inactiveObject.getId().getSystemID(), inactiveObject.getId().getObjectId(), null);
        assertThat(commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD).statusCode()).isEqualTo(404);
    }

    @Test
    void testInvoke_asAdmin_returns403() {
        CommandBody req = CommandBody.forInvoke("activate", adminSystemId, ADMIN_EMAIL,
                activeObject.getId().getSystemID(), activeObject.getId().getObjectId(), null);
        assertThat(commandApi.invokeCommandRaw(req, ADMIN_PASSWORD).statusCode()).isEqualTo(403);
    }

    @Test
    void testInvoke_asOperator_returns403() {
        CommandBody req = CommandBody.forInvoke("activate", operatorSystemId, OPERATOR_EMAIL,
                activeObject.getId().getSystemID(), activeObject.getId().getObjectId(), null);
        assertThat(commandApi.invokeCommandRaw(req, OPERATOR_PASSWORD).statusCode()).isEqualTo(403);
    }

    @Test
    void testInvoke_wrongPassword_returns401() {
        CommandBody req = CommandBody.forInvoke("activate", endUserSystemId, ENDUSER_EMAIL,
                activeObject.getId().getSystemID(), activeObject.getId().getObjectId(), null);
        assertThat(commandApi.invokeCommandRaw(req, "WrongPass9!").statusCode()).isEqualTo(401);
    }
}
