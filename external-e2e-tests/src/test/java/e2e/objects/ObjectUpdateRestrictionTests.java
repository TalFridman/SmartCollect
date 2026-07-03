package e2e.objects;

import e2e.BaseTest;
import e2e.model.ObjectBody;
import e2e.model.ObjectId;
import e2e.model.UserRef;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sprint-4 spec: OPERATOR may update Objects via PUT, but must never be able to change
 * the object's creationTimestamp or its unique-identifier fields (id/objectId/systemID).
 * ObjectServiceImpl#updateObject intentionally never reads those fields from the request body.
 */
public class ObjectUpdateRestrictionTests extends BaseTest {

    private String operatorSystemId;
    private String secondOperatorSystemId;
    private String endUserSystemId;
    private ObjectBody original;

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

        original = objectApi.createObject(
                ObjectBody.forCreate("BIN", "OriginalAlias", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    private ObjectBody refetch() {
        return objectApi.getObject(original.getId().getSystemID(), original.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
    }

    @Test
    void testUpdate_creationTimestampCannotBeChanged() {
        String originalTimestamp = original.getCreationTimestamp();

        ObjectBody update = new ObjectBody();
        update.setCreationTimestamp("2099-01-01T00:00:00Z");
        update.setAlias("Touched");
        objectApi.updateObject(original.getId().getSystemID(), original.getId().getObjectId(), update,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        ObjectBody after = refetch();
        assertThat(after.getCreationTimestamp()).isEqualTo(originalTimestamp);
    }

    @Test
    void testUpdate_objectIdCannotBeChanged() {
        ObjectBody update = new ObjectBody();
        update.setId(new ObjectId(SYSTEM_ID, "some-other-uuid"));
        update.setAlias("Touched2");
        objectApi.updateObject(original.getId().getSystemID(), original.getId().getObjectId(), update,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        ObjectBody after = refetch();
        assertThat(after.getId().getObjectId()).isEqualTo(original.getId().getObjectId());
        assertThat(after.getAlias()).isEqualTo("Touched2");
    }

    @Test
    void testUpdate_systemIDCannotBeChanged() {
        ObjectBody update = new ObjectBody();
        update.setId(new ObjectId("some.other.system", original.getId().getObjectId()));
        update.setAlias("Touched3");
        objectApi.updateObject(original.getId().getSystemID(), original.getId().getObjectId(), update,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        ObjectBody after = refetch();
        assertThat(after.getId().getSystemID()).isEqualTo(SYSTEM_ID);
    }

    @Test
    void testUpdate_createdByCannotBeChanged() {
        ObjectBody update = new ObjectBody();
        update.setCreatedBy(UserRef.of(SYSTEM_ID, "someone-else@e2e.test"));
        update.setAlias("Touched4");
        objectApi.updateObject(original.getId().getSystemID(), original.getId().getObjectId(), update,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        ObjectBody after = refetch();
        assertThat(after.getCreatedBy().getUserId().getEmail()).isEqualTo(OPERATOR_EMAIL);
    }

    @Test
    void testUpdate_partialUpdate_onlyStatusField_othersUnchanged() {
        ObjectBody update = new ObjectBody();
        update.setStatus("MAINTENANCE");
        objectApi.updateObject(original.getId().getSystemID(), original.getId().getObjectId(), update,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        ObjectBody after = refetch();
        assertThat(after.getStatus()).isEqualTo("MAINTENANCE");
        assertThat(after.getAlias()).isEqualTo("OriginalAlias");
        assertThat(after.getType()).isEqualTo("BIN");
        assertThat(after.getActive()).isTrue();
    }

    @Test
    void testUpdate_activeFlagCanBeToggledOff() {
        ObjectBody update = new ObjectBody();
        update.setActive(false);
        objectApi.updateObject(original.getId().getSystemID(), original.getId().getObjectId(), update,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        ObjectBody after = refetch();
        assertThat(after.getActive()).isFalse();
    }

    @Test
    void testUpdate_locationCanBeChanged() {
        ObjectBody update = new ObjectBody();
        update.setLocation(new e2e.model.Location(31.5, 34.5));
        objectApi.updateObject(original.getId().getSystemID(), original.getId().getObjectId(), update,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        ObjectBody after = refetch();
        assertThat(after.getLocation().getLat()).isEqualTo(31.5);
        assertThat(after.getLocation().getLng()).isEqualTo(34.5);
    }

    @Test
    void testUpdate_objectDetailsCanBeReplaced() {
        ObjectBody update = new ObjectBody();
        update.setObjectDetails(Map.of("fillLevel", 42));
        objectApi.updateObject(original.getId().getSystemID(), original.getId().getObjectId(), update,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        ObjectBody after = refetch();
        assertThat(after.getObjectDetails()).containsEntry("fillLevel", 42);
    }

    @Test
    void testUpdate_blankType_returns400() {
        ObjectBody update = new ObjectBody();
        update.setType("   ");
        Response r = objectApi.updateObjectRaw(original.getId().getSystemID(), original.getId().getObjectId(),
                update, operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testUpdate_blankAlias_returns400() {
        ObjectBody update = new ObjectBody();
        update.setAlias("");
        Response r = objectApi.updateObjectRaw(original.getId().getSystemID(), original.getId().getObjectId(),
                update, operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testUpdate_blankStatus_returns400() {
        ObjectBody update = new ObjectBody();
        update.setStatus("   ");
        Response r = objectApi.updateObjectRaw(original.getId().getSystemID(), original.getId().getObjectId(),
                update, operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testUpdate_nonExistentObject_returns404() {
        ObjectBody update = new ObjectBody();
        update.setAlias("DoesNotMatter");
        Response r = objectApi.updateObjectRaw(SYSTEM_ID, "no-such-object-id",
                update, operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(404);
    }

    @Test
    void testUpdate_wrongPassword_returns401() {
        ObjectBody update = new ObjectBody();
        update.setAlias("DoesNotMatter");
        Response r = objectApi.updateObjectRaw(original.getId().getSystemID(), original.getId().getObjectId(),
                update, operatorSystemId, OPERATOR_EMAIL, "WrongPass1!");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testUpdate_asEndUser_returns403() {
        ObjectBody update = new ObjectBody();
        update.setAlias("DoesNotMatter");
        Response r = objectApi.updateObjectRaw(original.getId().getSystemID(), original.getId().getObjectId(),
                update, endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testUpdate_asAdmin_returns403() {
        ObjectBody update = new ObjectBody();
        update.setAlias("DoesNotMatter");
        Response r = objectApi.updateObjectRaw(original.getId().getSystemID(), original.getId().getObjectId(),
                update, adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testUpdate_byDifferentOperator_notTheCreator_stillSucceeds() {
        ObjectBody update = new ObjectBody();
        update.setAlias("UpdatedByOtherOperator");
        objectApi.updateObject(original.getId().getSystemID(), original.getId().getObjectId(), update,
                secondOperatorSystemId, "operator2@e2e.test", "Oper8!e2e2");

        ObjectBody after = refetch();
        assertThat(after.getAlias()).isEqualTo("UpdatedByOtherOperator");
    }
}
