package e2e.objects;

import e2e.BaseTest;
import e2e.model.Location;
import e2e.model.ObjectBody;
import e2e.model.UserRef;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class ObjectCreateEdgeCasesTests extends BaseTest {

    private String operatorSystemId;
    private String secondOperatorSystemId;

    @BeforeEach
    void setUp() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse op2 = userApi.createUser(
                new UserRequest("operator2@e2e.test", "Oper8!e2e2", OPERATOR_ROLE, "Operator2", "op2.png"));
        secondOperatorSystemId = op2.getUserId().getSystemID();
    }

    @Test
    void testCreate_withPrePopulatedObjectDetails_areKept() {
        ObjectBody body = ObjectBody.forCreate("BIN", "PreDetails", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        body.setObjectDetails(Map.of("fillLevel", 33));

        ObjectBody created = objectApi.createObject(body, OPERATOR_PASSWORD);

        assertThat(created.getObjectDetails()).containsEntry("fillLevel", 33);
    }

    @Test
    void testCreate_withoutObjectDetails_defaultsToEmptyMap() {
        ObjectBody body = ObjectBody.forCreate("BIN", "NoDetails", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);

        ObjectBody created = objectApi.createObject(body, OPERATOR_PASSWORD);

        assertThat(created.getObjectDetails()).isNotNull().isEmpty();
    }

    @Test
    void testCreate_withLocation_isPreserved() {
        ObjectBody body = ObjectBody.forCreate("TRUCK", "WithLoc", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        body.setLocation(new Location(29.5, 35.1));

        ObjectBody created = objectApi.createObject(body, OPERATOR_PASSWORD);

        assertThat(created.getLocation().getLat()).isEqualTo(29.5);
        assertThat(created.getLocation().getLng()).isEqualTo(35.1);
    }

    @Test
    void testCreate_withoutLocation_defaultsToNullLatLng() {
        ObjectBody body = ObjectBody.forCreate("TRUCK", "NoLoc", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);

        ObjectBody created = objectApi.createObject(body, OPERATOR_PASSWORD);

        assertThat(created.getLocation()).isNotNull();
        assertThat(created.getLocation().getLat()).isNull();
        assertThat(created.getLocation().getLng()).isNull();
    }

    @Test
    void testCreate_sameAliasTwice_generatesDifferentObjectIds() {
        ObjectBody first = objectApi.createObject(
                ObjectBody.forCreate("BIN", "DupAlias", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        ObjectBody second = objectApi.createObject(
                ObjectBody.forCreate("BIN", "DupAlias", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        assertThat(first.getId().getObjectId()).isNotEqualTo(second.getId().getObjectId());
    }

    @Test
    void testCreate_createdByUserIdSystemIDNull_returns400() {
        ObjectBody body = new ObjectBody();
        body.setType("BIN");
        body.setAlias("BadCreatedBy1");
        body.setStatus("ACTIVE");
        body.setActive(true);
        body.setCreatedBy(UserRef.of(null, OPERATOR_EMAIL));

        Response r = objectApi.createObjectRaw(body, OPERATOR_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_createdByUserIdEmailNull_returns400() {
        ObjectBody body = new ObjectBody();
        body.setType("BIN");
        body.setAlias("BadCreatedBy2");
        body.setStatus("ACTIVE");
        body.setActive(true);
        body.setCreatedBy(UserRef.of(operatorSystemId, null));

        Response r = objectApi.createObjectRaw(body, OPERATOR_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_createdByReferencesDifferentUserThanPasswordBelongsTo_returns401() {
        ObjectBody body = ObjectBody.forCreate("BIN", "MismatchedCreator", "ACTIVE", true,
                operatorSystemId, OPERATOR_EMAIL);

        // Authenticating with the SECOND operator's password while createdBy claims the FIRST operator
        Response r = objectApi.createObjectRaw(body, "Oper8!e2e2");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testCreate_typeIsNotNormalized_lowercasePreserved() {
        ObjectBody body = ObjectBody.forCreate("bin", "LowerType", "active", true, operatorSystemId, OPERATOR_EMAIL);

        ObjectBody created = objectApi.createObject(body, OPERATOR_PASSWORD);

        assertThat(created.getType()).isEqualTo("bin");
        assertThat(created.getStatus()).isEqualTo("active");
    }

    @Test
    void testCreate_byDifferentOperators_bothSucceedIndependently() {
        ObjectBody first = objectApi.createObject(
                ObjectBody.forCreate("BIN", "Op1Bin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        ObjectBody second = objectApi.createObject(
                ObjectBody.forCreate("BIN", "Op2Bin", "ACTIVE", true, secondOperatorSystemId, "operator2@e2e.test"),
                "Oper8!e2e2");

        assertThat(first.getCreatedBy().getUserId().getEmail()).isEqualTo(OPERATOR_EMAIL);
        assertThat(second.getCreatedBy().getUserId().getEmail()).isEqualTo("operator2@e2e.test");
    }
}
