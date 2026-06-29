package e2e.commands;

import e2e.BaseTest;
import e2e.model.CommandBody;
import e2e.model.ObjectBody;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class CommandCrudTests extends BaseTest {

    private String operatorSystemId;
    private String endUserSystemId;
    private ObjectBody testObject;

    @BeforeEach
    void setUpForCommands() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse eu = userApi.createUser(
                new UserRequest(ENDUSER_EMAIL, ENDUSER_PASSWORD, ENDUSER_ROLE, ENDUSER_USERNAME, ENDUSER_AVATAR));
        endUserSystemId = eu.getUserId().getSystemID();

        testObject = objectApi.createObject(
                ObjectBody.forCreate("BIN", "CommandTestBin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    @Test
    void testInvokeCommand_returnsArrayWithOneElement() {
        CommandBody req = CommandBody.forInvoke("activate",
                endUserSystemId, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(),
                null);

        List<CommandBody> result = commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        assertThat(result).hasSize(1);
    }

    @Test
    void testInvokeCommand_commandNameMatchesRequest() {
        CommandBody req = CommandBody.forInvoke("deactivate",
                endUserSystemId, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(),
                null);

        List<CommandBody> result = commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        assertThat(result.get(0).getCommand()).isEqualTo("deactivate");
    }

    @Test
    void testInvokeCommand_isStoredInAdminHistory() {
        CommandBody req = CommandBody.forInvoke("get_status",
                endUserSystemId, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(),
                null);

        commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        List<CommandBody> history = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);
        assertThat(history).hasSizeGreaterThanOrEqualTo(1);
        assertThat(history).anyMatch(c -> "get_status".equals(c.getCommand()));
    }

    @Test
    void testInvokeCommand_preservesCommandAttributes() {
        Map<String, Object> attrs = Map.of("mode", "full", "priority", 1);
        CommandBody req = CommandBody.forInvoke("collect",
                endUserSystemId, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(),
                attrs);

        List<CommandBody> result = commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        assertThat(result.get(0).getCommandAttributes()).containsEntry("mode", "full");
    }

    @Test
    void testInvokeMultipleCommands_allAppearInAdminHistory() {
        for (String name : List.of("cmd_a", "cmd_b", "cmd_c")) {
            commandApi.invokeCommand(
                    CommandBody.forInvoke(name, endUserSystemId, ENDUSER_EMAIL,
                            testObject.getId().getSystemID(), testObject.getId().getObjectId(), null),
                    ENDUSER_PASSWORD);
        }

        List<CommandBody> history = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);

        assertThat(history).hasSizeGreaterThanOrEqualTo(3);
        assertThat(history).extracting(CommandBody::getCommand)
                .contains("cmd_a", "cmd_b", "cmd_c");
    }

    @Test
    void testInvokeCommand_invocationTimestampIsSet() {
        CommandBody req = CommandBody.forInvoke("timestamp_check",
                endUserSystemId, ENDUSER_EMAIL,
                testObject.getId().getSystemID(), testObject.getId().getObjectId(),
                null);

        List<CommandBody> result = commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        assertThat(result.get(0).getInvocationTimestamp()).isNotNull();
    }
}
