package e2e.objects;

import e2e.BaseTest;
import e2e.model.ObjectBody;
import e2e.model.ObjectChildId;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class ObjectCrudTests extends BaseTest {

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
    void testCreateObject_asOperator_returnsObjectWithAssignedId() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "Bin-Alpha", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getId().getObjectId()).isNotBlank();
        assertThat(created.getId().getSystemID()).isEqualTo(SYSTEM_ID);
        assertThat(created.getCreationTimestamp()).isNotNull();
    }

    @Test
    void testCreateObject_thenGetById_operatorSeesObject() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("TRUCK", "Truck-1", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        ObjectBody fetched = objectApi.getObject(
                created.getId().getSystemID(), created.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        assertThat(fetched.getAlias()).isEqualTo("Truck-1");
        assertThat(fetched.getType()).isEqualTo("TRUCK");
    }

    @Test
    void testGetObject_asEndUser_activeObject_succeeds() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "ActiveBin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        ObjectBody fetched = objectApi.getObject(
                created.getId().getSystemID(), created.getId().getObjectId(),
                endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD);

        assertThat(fetched.getAlias()).isEqualTo("ActiveBin");
    }

    @Test
    void testGetObject_asEndUser_inactiveObject_returns404() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "InactiveBin", "INACTIVE", false, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        Response r = objectApi.getObjectRaw(
                created.getId().getSystemID(), created.getId().getObjectId(),
                endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD);

        assertThat(r.statusCode()).isEqualTo(404);
    }

    @Test
    void testGetObject_asAdmin_returns403() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "AdminBin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        Response r = objectApi.getObjectRaw(
                created.getId().getSystemID(), created.getId().getObjectId(),
                adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD);

        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testUpdateObject_aliasChange_reflectedOnGet() {
        ObjectBody created = objectApi.createObject(
                ObjectBody.forCreate("BIN", "OldAlias", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        ObjectBody update = new ObjectBody();
        update.setAlias("NewAlias");
        update.setType("BIN");
        update.setStatus("ACTIVE");
        update.setActive(true);
        objectApi.updateObject(
                created.getId().getSystemID(), created.getId().getObjectId(), update,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        ObjectBody fetched = objectApi.getObject(
                created.getId().getSystemID(), created.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        assertThat(fetched.getAlias()).isEqualTo("NewAlias");
    }

    @Test
    void testGetAllObjects_withPagination_returnsAll() {
        objectApi.createObject(ObjectBody.forCreate("BIN", "Bin1", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);
        objectApi.createObject(ObjectBody.forCreate("BIN", "Bin2", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);

        List<ObjectBody> objects = objectApi.getAllObjects(
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(objects).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void testGetAllObjects_withoutSizeAndPage_returns410() {
        Response r = objectApi.getAllObjectsRaw(operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(410);
    }

    @Test
    void testBindObjects_thenGetChildren_returnsBoundChild() {
        ObjectBody parent = objectApi.createObject(
                ObjectBody.forCreate("ROUTE", "Route-1", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        ObjectBody child = objectApi.createObject(
                ObjectBody.forCreate("BIN", "Bin-Child", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        objectApi.bindObjects(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        List<ObjectBody> children = objectApi.getChildren(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(children).extracting(o -> o.getId().getObjectId())
                .contains(child.getId().getObjectId());
    }

    @Test
    void testGetChildren_withoutSizeAndPage_returns410() {
        ObjectBody parent = objectApi.createObject(
                ObjectBody.forCreate("ROUTE", "Route-NoPage", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        Response r = objectApi.getChildrenRaw(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        assertThat(r.statusCode()).isEqualTo(410);
    }

    @Test
    void testGetParents_withoutSizeAndPage_returns410() {
        ObjectBody child = objectApi.createObject(
                ObjectBody.forCreate("BIN", "Bin-NoPage", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);

        Response r = objectApi.getParentsRaw(
                child.getId().getSystemID(), child.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        assertThat(r.statusCode()).isEqualTo(410);
    }

    @Test
    void testEndUser_getAllObjects_seesOnlyActiveObjects() {
        objectApi.createObject(ObjectBody.forCreate("BIN", "ActiveForEU", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);
        objectApi.createObject(ObjectBody.forCreate("BIN", "InactiveForEU", "INACTIVE", false, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);

        List<ObjectBody> objects = objectApi.getAllObjects(
                endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD, 20, 0);

        assertThat(objects).allMatch(o -> o.getActive() != null && o.getActive());
    }
}
