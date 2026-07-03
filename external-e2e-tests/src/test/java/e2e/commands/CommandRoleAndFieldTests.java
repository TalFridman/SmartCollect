package e2e.commands;

import e2e.BaseTest;
import e2e.model.CommandBody;
import e2e.model.ObjectBody;
import e2e.model.TargetObject;
import e2e.model.UserRef;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class CommandRoleAndFieldTests extends BaseTest {

    private String operatorSystemId;
    private String endUserSystemId;
    private ObjectBody testObject;

    @BeforeEach
    void setUp() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse eu = userApi.createUser(
                new UserRequest(ENDUSER_EMAIL, ENDUSER_PASSWORD, ENDUSER_ROLE, ENDUSER_USERNAME, ENDUSER_AVATAR));
        endUserSystemId = eu.getUserId().getSystemID();

        testObject = objectApi.createObject(
                ObjectBody.forCreate("BIN", "FieldTestBin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    @Test
    void testInvoke_targetObjectIdIsNull_returns400() {
        CommandBody req = new CommandBody();
        req.setCommand("noop");
        req.setInvokedBy(UserRef.of(endUserSystemId, ENDUSER_EMAIL));
        req.setTargetObject(new TargetObject(null));

        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testInvoke_invokedByUserIdSystemIDNull_returns400() {
        CommandBody req = CommandBody.forInvoke("noop", null, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(), null);

        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testInvoke_invokedByUserIdEmailNull_returns400() {
        CommandBody req = CommandBody.forInvoke("noop", endUserSystemId, null,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(), null);

        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testInvoke_blankCommandNameWhitespaceOnly_returns400() {
        CommandBody req = CommandBody.forInvoke("   ", endUserSystemId, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(), null);

        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testInvoke_asOperator_wrongPassword_returns401NotForbidden() {
        // authentication (password check) happens before role authorization
        CommandBody req = CommandBody.forInvoke("noop", operatorSystemId, OPERATOR_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(), null);

        Response r = commandApi.invokeCommandRaw(req, "WrongPass1!");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testInvoke_targetObjectFromDifferentSystemID_returns404() {
        CommandBody req = CommandBody.forInvoke("noop", endUserSystemId, ENDUSER_EMAIL,
                "some.other.system", testObject.getId().getObjectId(), null);

        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(404);
    }

    @Test
    void testInvoke_targetObjectIdBlank_returns404() {
        CommandBody req = CommandBody.forInvoke("noop", endUserSystemId, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), "", null);

        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(404);
    }

    @Test
    void testInvoke_invokedByReferencesNonExistentUser_returns401() {
        CommandBody req = CommandBody.forInvoke("noop", SYSTEM_ID, "ghost@e2e.test",
                testObject.getId().getSystemID(), testObject.getId().getObjectId(), null);

        Response r = commandApi.invokeCommandRaw(req, "GhostPass1!");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testInvoke_emptyCommandAttributesMap_succeeds() {
        CommandBody req = CommandBody.forInvoke("noop", endUserSystemId, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(), Map.of());

        List<CommandBody> result = commandApi.invokeCommand(req, ENDUSER_PASSWORD);
        assertThat(result).hasSize(1);
    }

    @Test
    void testInvoke_commandNameWithSpecialCharacters_succeeds() {
        CommandBody req = CommandBody.forInvoke("Bin-Collected!!!_v2", endUserSystemId, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(), null);

        List<CommandBody> result = commandApi.invokeCommand(req, ENDUSER_PASSWORD);
        assertThat(result.get(0).getCommand()).isEqualTo("Bin-Collected!!!_v2");
    }

    @Test
    void testInvoke_nestedAttributeValuesArePreserved() {
        Map<String, Object> attrs = Map.of(
                "nested", Map.of("a", 1, "b", "two"),
                "list", List.of(1, 2, 3));
        CommandBody req = CommandBody.forInvoke("complex_attrs", endUserSystemId, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(), attrs);

        List<CommandBody> result = commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        assertThat(result.get(0).getCommandAttributes()).containsKeys("nested", "list");
    }

    @Test
    void testInvoke_generatedCommandIdHasSystemID() {
        CommandBody req = CommandBody.forInvoke("id_check", endUserSystemId, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(), null);

        List<CommandBody> result = commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        assertThat(result.get(0).getId()).isNotNull();
        assertThat(result.get(0).getId().getSystemID()).isEqualTo(SYSTEM_ID);
    }
}
