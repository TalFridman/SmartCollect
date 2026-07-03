package e2e.objects;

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
import static org.assertj.core.api.Assertions.assertThat;

public class ObjectFinalGapFillerTests extends BaseTest {

    private String operatorSystemId;
    private String secondOperatorSystemId;
    private String endUserSystemId;

    @BeforeEach
    void setUp() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse op2 = userApi.createUser(
                new UserRequest("operator2@e2e.test", "Oper8!e2e2", OPERATOR_ROLE, "Operator2", "op2.png"));
        secondOperatorSystemId = op2.getUserId().getSystemID();

        UserResponse eu = userApi.createUser(
                new UserRequest(ENDUSER_EMAIL, ENDUSER_PASSWORD, ENDUSER_ROLE, ENDUSER_USERNAME, ENDUSER_AVATAR));
        endUserSystemId = eu.getUserId().getSystemID();
    }

    @Test
    void testGetObject_wrongPassword_returns401() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "GapBin1", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        Response r = objectApi.getObjectRaw(created.getId().getSystemID(), created.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, "WrongPass1!");

        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testGetObject_nonExistentSystemID_returns404() {
        Response r = objectApi.getObjectRaw("some.other.system", "whatever-id",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        assertThat(r.statusCode()).isEqualTo(404);
    }

    @Test
    void testCreateObject_isImmediatelyVisibleViaGetAllObjects() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "GapBin2", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        List<ObjectBody> all = objectApi.getAllObjects(operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 50, 0);

        assertThat(all).extracting(o -> o.getId().getObjectId()).contains(created.getId().getObjectId());
    }

    @Test
    void testUpdateObject_aliasChange_isReflectedInSearchByAlias() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "GapOldAlias", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        ObjectBody update = new ObjectBody();
        update.setAlias("GapNewAlias");
        objectApi.updateObject(created.getId().getSystemID(), created.getId().getObjectId(), update,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        List<ObjectBody> oldResults = objectApi.searchByAlias("GapOldAlias",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        List<ObjectBody> newResults = objectApi.searchByAlias("GapNewAlias",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(oldResults).isEmpty();
        assertThat(newResults).extracting(o -> o.getId().getObjectId()).contains(created.getId().getObjectId());
    }

    @Test
    void testInvokeCommand_onObjectCreatedByDifferentOperator_stillSucceeds() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "GapBin3", "ACTIVE", true, secondOperatorSystemId, "operator2@e2e.test"),
                "Oper8!e2e2");

        CommandBody req = CommandBody.forInvoke("cross_operator_cmd", endUserSystemId, ENDUSER_EMAIL,
                created.getId().getSystemID(), created.getId().getObjectId(), null);
        List<CommandBody> result = commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        assertThat(result).hasSize(1);
    }

    @Test
    void testSearchByLocation_wrongPassword_returns401() {
        Response r = objectApi.searchByLocationRaw(32.0, 34.0, 10, null,
                operatorSystemId, OPERATOR_EMAIL, "WrongPass1!", 20, 0);
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testUpdateObject_multipleSequentialUpdates_lastWriteWins() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "GapSeq", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        ObjectBody update1 = new ObjectBody();
        update1.setStatus("STEP_ONE");
        objectApi.updateObject(created.getId().getSystemID(), created.getId().getObjectId(), update1,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        ObjectBody update2 = new ObjectBody();
        update2.setStatus("STEP_TWO");
        objectApi.updateObject(created.getId().getSystemID(), created.getId().getObjectId(), update2,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        ObjectBody fetched = objectApi.getObject(created.getId().getSystemID(), created.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        assertThat(fetched.getStatus()).isEqualTo("STEP_TWO");
    }
}
