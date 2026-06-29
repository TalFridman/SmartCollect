package e2e.objects;

import e2e.BaseTest;
import e2e.model.ObjectBody;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class ObjectValidationTests extends BaseTest {

    private String operatorSystemId;
    private String endUserSystemId;

    @BeforeEach
    void setUpUsers() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse eu = userApi.createUser(
                new UserRequest(ENDUSER_EMAIL, ENDUSER_PASSWORD, ENDUSER_ROLE, ENDUSER_USERNAME, ENDUSER_AVATAR));
        endUserSystemId = eu.getUserId().getSystemID();
    }

    @Test
    void testCreate_nullType_returns400() {
        ObjectBody b = ObjectBody.forCreate(null, "Bin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        assertThat(objectApi.createObjectRaw(b, OPERATOR_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_blankType_returns400() {
        ObjectBody b = ObjectBody.forCreate("", "Bin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        assertThat(objectApi.createObjectRaw(b, OPERATOR_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_whitespaceType_returns400() {
        ObjectBody b = ObjectBody.forCreate("   ", "Bin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        assertThat(objectApi.createObjectRaw(b, OPERATOR_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_nullAlias_returns400() {
        ObjectBody b = ObjectBody.forCreate("BIN", null, "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        assertThat(objectApi.createObjectRaw(b, OPERATOR_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_blankAlias_returns400() {
        ObjectBody b = ObjectBody.forCreate("BIN", "", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        assertThat(objectApi.createObjectRaw(b, OPERATOR_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_whitespaceAlias_returns400() {
        ObjectBody b = ObjectBody.forCreate("BIN", "   ", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        assertThat(objectApi.createObjectRaw(b, OPERATOR_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_nullStatus_returns400() {
        ObjectBody b = ObjectBody.forCreate("BIN", "Bin", null, true, operatorSystemId, OPERATOR_EMAIL);
        assertThat(objectApi.createObjectRaw(b, OPERATOR_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_blankStatus_returns400() {
        ObjectBody b = ObjectBody.forCreate("BIN", "Bin", "", true, operatorSystemId, OPERATOR_EMAIL);
        assertThat(objectApi.createObjectRaw(b, OPERATOR_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_whitespaceStatus_returns400() {
        ObjectBody b = ObjectBody.forCreate("BIN", "Bin", "   ", true, operatorSystemId, OPERATOR_EMAIL);
        assertThat(objectApi.createObjectRaw(b, OPERATOR_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_nullActive_returns400() {
        ObjectBody b = new ObjectBody();
        b.setType("BIN");
        b.setAlias("Bin");
        b.setStatus("ACTIVE");
        // active intentionally left null
        b.setCreatedBy(e2e.model.UserRef.of(operatorSystemId, OPERATOR_EMAIL));
        assertThat(objectApi.createObjectRaw(b, OPERATOR_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_missingCreatedBy_returns400() {
        ObjectBody b = new ObjectBody();
        b.setType("BIN");
        b.setAlias("Bin");
        b.setStatus("ACTIVE");
        b.setActive(true);
        // createdBy intentionally omitted
        assertThat(objectApi.createObjectRaw(b, OPERATOR_PASSWORD).statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_asEndUser_returns403() {
        ObjectBody b = ObjectBody.forCreate("BIN", "Bin", "ACTIVE", true, endUserSystemId, ENDUSER_EMAIL);
        Response r = objectApi.createObjectRaw(b, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testCreate_asAdmin_returns403() {
        ObjectBody b = ObjectBody.forCreate("BIN", "Bin", "ACTIVE", true, adminSystemId, ADMIN_EMAIL);
        Response r = objectApi.createObjectRaw(b, ADMIN_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testCreate_wrongPassword_returns401() {
        ObjectBody b = ObjectBody.forCreate("BIN", "Bin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        Response r = objectApi.createObjectRaw(b, "WrongPass9!");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testUpdate_byEndUser_returns403() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "Bin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        ObjectBody update = new ObjectBody();
        update.setAlias("NewAlias");
        update.setType("BIN");
        update.setStatus("ACTIVE");
        update.setActive(true);

        Response r = objectApi.updateObjectRaw(
                created.getId().getSystemID(), created.getId().getObjectId(), update,
                endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testUpdate_byAdmin_returns403() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "Bin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        ObjectBody update = new ObjectBody();
        update.setAlias("NewAlias");
        update.setType("BIN");
        update.setStatus("ACTIVE");
        update.setActive(true);

        Response r = objectApi.updateObjectRaw(
                created.getId().getSystemID(), created.getId().getObjectId(), update,
                adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testGet_nonExistentObject_returns404() {
        Response r = objectApi.getObjectRaw(SYSTEM_ID, "nonexistent-object-id-9999",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(404);
    }
}
