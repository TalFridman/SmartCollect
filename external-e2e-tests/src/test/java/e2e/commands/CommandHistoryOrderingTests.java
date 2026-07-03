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

public class CommandHistoryOrderingTests extends BaseTest {

    private String operatorSystemId;
    private String endUserSystemId;
    private ObjectBody objectA;
    private ObjectBody objectB;

    @BeforeEach
    void setUp() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse eu = userApi.createUser(
                new UserRequest(ENDUSER_EMAIL, ENDUSER_PASSWORD, ENDUSER_ROLE, ENDUSER_USERNAME, ENDUSER_AVATAR));
        endUserSystemId = eu.getUserId().getSystemID();

        objectA = objectApi.createObject(
                ObjectBody.forCreate("BIN", "HistObjectA", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        objectB = objectApi.createObject(
                ObjectBody.forCreate("TRUCK", "HistObjectB", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    @Test
    void testGetAllCommands_consecutivePages_areDisjoint() {
        commandApi.invokeCommand(CommandBody.forInvoke("hist_1", endUserSystemId, ENDUSER_EMAIL,
                objectA.getId().getSystemID(), objectA.getId().getObjectId(), null), ENDUSER_PASSWORD);
        commandApi.invokeCommand(CommandBody.forInvoke("hist_2", endUserSystemId, ENDUSER_EMAIL,
                objectA.getId().getSystemID(), objectA.getId().getObjectId(), null), ENDUSER_PASSWORD);

        List<CommandBody> page0 = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 1, 0);
        List<CommandBody> page1 = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 1, 1);

        assertThat(page0).hasSize(1);
        assertThat(page1).hasSize(1);
        assertThat(page0.get(0).getId().getCommandId()).isNotEqualTo(page1.get(0).getId().getCommandId());
    }

    @Test
    void testGetAllCommands_afterDeleteAll_thenNewInvocation_onlyNewOneAppears() {
        commandApi.invokeCommand(CommandBody.forInvoke("to_be_deleted", endUserSystemId, ENDUSER_EMAIL,
                objectA.getId().getSystemID(), objectA.getId().getObjectId(), null), ENDUSER_PASSWORD);
        adminApi.deleteAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD);

        commandApi.invokeCommand(CommandBody.forInvoke("survivor", endUserSystemId, ENDUSER_EMAIL,
                objectA.getId().getSystemID(), objectA.getId().getObjectId(), null), ENDUSER_PASSWORD);

        List<CommandBody> history = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);

        assertThat(history).hasSize(1);
        assertThat(history.get(0).getCommand()).isEqualTo("survivor");
    }

    @Test
    void testGetAllCommands_multipleTargetObjects_bothAppearWithCorrectTargets() {
        commandApi.invokeCommand(CommandBody.forInvoke("on_a", endUserSystemId, ENDUSER_EMAIL,
                objectA.getId().getSystemID(), objectA.getId().getObjectId(), null), ENDUSER_PASSWORD);
        commandApi.invokeCommand(CommandBody.forInvoke("on_b", endUserSystemId, ENDUSER_EMAIL,
                objectB.getId().getSystemID(), objectB.getId().getObjectId(), null), ENDUSER_PASSWORD);

        List<CommandBody> history = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);

        CommandBody cmdOnA = history.stream().filter(c -> "on_a".equals(c.getCommand())).findFirst().orElseThrow();
        CommandBody cmdOnB = history.stream().filter(c -> "on_b".equals(c.getCommand())).findFirst().orElseThrow();

        assertThat(cmdOnA.getTargetObject().getId().getObjectId()).isEqualTo(objectA.getId().getObjectId());
        assertThat(cmdOnB.getTargetObject().getId().getObjectId()).isEqualTo(objectB.getId().getObjectId());
    }

    @Test
    void testGetAllCommands_commandAttributesSurviveAdminExport() {
        Map<String, Object> attrs = Map.of("severity", "high", "count", 3);
        commandApi.invokeCommand(CommandBody.forInvoke("attrs_export", endUserSystemId, ENDUSER_EMAIL,
                objectA.getId().getSystemID(), objectA.getId().getObjectId(), attrs), ENDUSER_PASSWORD);

        List<CommandBody> history = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);
        CommandBody found = history.stream().filter(c -> "attrs_export".equals(c.getCommand())).findFirst().orElseThrow();

        assertThat(found.getCommandAttributes()).containsEntry("severity", "high").containsEntry("count", 3);
    }

    @Test
    void testGetAllCommands_invokedByFieldMatchesInvokingEndUser() {
        commandApi.invokeCommand(CommandBody.forInvoke("invoker_check", endUserSystemId, ENDUSER_EMAIL,
                objectA.getId().getSystemID(), objectA.getId().getObjectId(), null), ENDUSER_PASSWORD);

        List<CommandBody> history = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);
        CommandBody found = history.stream().filter(c -> "invoker_check".equals(c.getCommand())).findFirst().orElseThrow();

        assertThat(found.getInvokedBy().getUserId().getEmail()).isEqualTo(ENDUSER_EMAIL);
    }

    @Test
    void testGetAllCommands_sizeOne_returnsExactlyOneRegardlessOfHistorySize() {
        for (int i = 0; i < 4; i++) {
            commandApi.invokeCommand(CommandBody.forInvoke("bulk_" + i, endUserSystemId, ENDUSER_EMAIL,
                    objectA.getId().getSystemID(), objectA.getId().getObjectId(), null), ENDUSER_PASSWORD);
        }

        List<CommandBody> page = adminApi.getAllCommands(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 1, 0);
        assertThat(page).hasSize(1);
    }

    @Test
    void testGetAllCommands_commandIdIsUniquePerInvocation() {
        List<CommandBody> first = commandApi.invokeCommand(CommandBody.forInvoke("uniq_1", endUserSystemId, ENDUSER_EMAIL,
                objectA.getId().getSystemID(), objectA.getId().getObjectId(), null), ENDUSER_PASSWORD);
        List<CommandBody> second = commandApi.invokeCommand(CommandBody.forInvoke("uniq_2", endUserSystemId, ENDUSER_EMAIL,
                objectA.getId().getSystemID(), objectA.getId().getObjectId(), null), ENDUSER_PASSWORD);

        assertThat(first.get(0).getId().getCommandId()).isNotEqualTo(second.get(0).getId().getCommandId());
    }
}
