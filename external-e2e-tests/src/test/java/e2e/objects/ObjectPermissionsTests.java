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

/**
 * Sprint-4 spec: OPERATOR may retrieve/search objects without any active-state limitation,
 * while END_USER may only ever see active objects (inactive ones must appear as "not found").
 * ADMIN is blocked from all object read/search operations (requireNonAdmin).
 */
public class ObjectPermissionsTests extends BaseTest {

    private String operatorSystemId;
    private String endUserSystemId;
    private ObjectBody activeBin;
    private ObjectBody inactiveBin;

    @BeforeEach
    void setUp() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse eu = userApi.createUser(
                new UserRequest(ENDUSER_EMAIL, ENDUSER_PASSWORD, ENDUSER_ROLE, ENDUSER_USERNAME, ENDUSER_AVATAR));
        endUserSystemId = eu.getUserId().getSystemID();

        activeBin = objectApi.createObject(
                ObjectBody.forCreate("BIN", "PermAlpha", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        inactiveBin = objectApi.createObject(
                ObjectBody.forCreate("BIN", "PermAlpha", "RETIRED", false, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    // ── OPERATOR sees inactive objects everywhere ───────────────────────

    @Test
    void testGetObject_asOperator_inactiveObject_succeeds() {
        ObjectBody fetched = objectApi.getObject(
                inactiveBin.getId().getSystemID(), inactiveBin.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        assertThat(fetched.getActive()).isFalse();
    }

    @Test
    void testSearchByAlias_asOperator_includesInactiveObjects() {
        List<ObjectBody> results = objectApi.searchByAlias("PermAlpha",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(results).extracting(o -> o.getId().getObjectId())
                .contains(activeBin.getId().getObjectId(), inactiveBin.getId().getObjectId());
    }

    @Test
    void testSearchByAliasPattern_asOperator_includesInactiveObjects() {
        List<ObjectBody> results = objectApi.searchByAliasPattern("PermAl",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(results).extracting(o -> o.getId().getObjectId())
                .contains(activeBin.getId().getObjectId(), inactiveBin.getId().getObjectId());
    }

    @Test
    void testSearchByType_asOperator_includesInactiveObjects() {
        List<ObjectBody> results = objectApi.searchByType("BIN",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 50, 0);
        assertThat(results).extracting(o -> o.getId().getObjectId())
                .contains(activeBin.getId().getObjectId(), inactiveBin.getId().getObjectId());
    }

    @Test
    void testSearchByStatus_asOperator_includesInactiveObjects() {
        List<ObjectBody> results = objectApi.searchByStatus("RETIRED",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(results).extracting(o -> o.getId().getObjectId())
                .contains(inactiveBin.getId().getObjectId());
    }

    @Test
    void testGetChildren_asOperator_inactiveParent_succeeds() {
        ObjectBody child = objectApi.createObject(
                ObjectBody.forCreate("BIN", "ChildOfInactive", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        objectApi.bindObjects(
                inactiveBin.getId().getSystemID(), inactiveBin.getId().getObjectId(),
                ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        List<ObjectBody> children = objectApi.getChildren(
                inactiveBin.getId().getSystemID(), inactiveBin.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(children).extracting(o -> o.getId().getObjectId())
                .contains(child.getId().getObjectId());
    }

    @Test
    void testGetParents_asOperator_inactiveChild_succeeds() {
        ObjectBody parent = objectApi.createObject(
                ObjectBody.forCreate("ROUTE", "ParentOfInactive", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        objectApi.bindObjects(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(inactiveBin.getId().getSystemID(), inactiveBin.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        List<ObjectBody> parents = objectApi.getParents(
                inactiveBin.getId().getSystemID(), inactiveBin.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(parents).extracting(o -> o.getId().getObjectId())
                .contains(parent.getId().getObjectId());
    }

    // ── END_USER only ever sees active objects ──────────────────────────

    @Test
    void testSearchByAliasPattern_asEndUser_excludesInactiveObjects() {
        List<ObjectBody> results = objectApi.searchByAliasPattern("PermAl",
                endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD, 20, 0);
        assertThat(results).extracting(o -> o.getId().getObjectId())
                .contains(activeBin.getId().getObjectId())
                .doesNotContain(inactiveBin.getId().getObjectId());
    }

    @Test
    void testSearchByStatus_asEndUser_excludesInactiveObjects() {
        List<ObjectBody> results = objectApi.searchByStatus("RETIRED",
                endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD, 20, 0);
        assertThat(results).extracting(o -> o.getId().getObjectId())
                .doesNotContain(inactiveBin.getId().getObjectId());
    }

    @Test
    void testGetChildren_asEndUser_inactiveParent_treatedAsNotFound() {
        ObjectBody child = objectApi.createObject(
                ObjectBody.forCreate("BIN", "ChildOfInactive2", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        objectApi.bindObjects(
                inactiveBin.getId().getSystemID(), inactiveBin.getId().getObjectId(),
                ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        Response withParams = io.restassured.RestAssured.given()
                .queryParam("userSystemID", endUserSystemId)
                .queryParam("userEmail", ENDUSER_EMAIL)
                .queryParam("userPassword", ENDUSER_PASSWORD)
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/objects/{sysId}/{objId}/children",
                        inactiveBin.getId().getSystemID(), inactiveBin.getId().getObjectId());

        assertThat(withParams.statusCode()).isEqualTo(404);
    }

    @Test
    void testGetParents_asEndUser_inactiveChild_treatedAsNotFound() {
        ObjectBody parent = objectApi.createObject(
                ObjectBody.forCreate("ROUTE", "ParentOfInactive2", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        objectApi.bindObjects(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(inactiveBin.getId().getSystemID(), inactiveBin.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        Response r = io.restassured.RestAssured.given()
                .queryParam("userSystemID", endUserSystemId)
                .queryParam("userEmail", ENDUSER_EMAIL)
                .queryParam("userPassword", ENDUSER_PASSWORD)
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/objects/{sysId}/{objId}/parents",
                        inactiveBin.getId().getSystemID(), inactiveBin.getId().getObjectId());

        assertThat(r.statusCode()).isEqualTo(404);
    }

    // ── ADMIN is blocked from all object read/search operations ────────

    @Test
    void testGetAllObjects_asAdmin_returns403() {
        // objectApi.getAllObjectsRaw() intentionally omits size/page (used for the
        // 410-deprecated test); the paginated form is required to reach the auth check.
        Response r = io.restassured.RestAssured.given()
                .queryParam("userSystemID", adminSystemId)
                .queryParam("userEmail", ADMIN_EMAIL)
                .queryParam("userPassword", ADMIN_PASSWORD)
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/objects");
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testSearchByAlias_asAdmin_returns403() {
        Response r = objectApi.searchByAliasRaw("PermAlpha", adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testSearchByAliasPattern_asAdmin_returns403() {
        Response r = objectApi.searchByAliasPatternRaw("PermAl", adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testSearchByType_asAdmin_returns403() {
        Response r = objectApi.searchByTypeRaw("BIN", adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testSearchByStatus_asAdmin_returns403() {
        Response r = objectApi.searchByStatusRaw("ACTIVE", adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testSearchByLocation_asAdmin_returns403() {
        Response r = objectApi.searchByLocationRaw(32.0, 34.0, 10, null, adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testGetChildren_asAdmin_returns403() {
        Response withParams = io.restassured.RestAssured.given()
                .queryParam("userSystemID", adminSystemId)
                .queryParam("userEmail", ADMIN_EMAIL)
                .queryParam("userPassword", ADMIN_PASSWORD)
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/objects/{sysId}/{objId}/children",
                        activeBin.getId().getSystemID(), activeBin.getId().getObjectId());
        assertThat(withParams.statusCode()).isEqualTo(403);
    }

    @Test
    void testGetParents_asAdmin_returns403() {
        Response r = io.restassured.RestAssured.given()
                .queryParam("userSystemID", adminSystemId)
                .queryParam("userEmail", ADMIN_EMAIL)
                .queryParam("userPassword", ADMIN_PASSWORD)
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/objects/{sysId}/{objId}/parents",
                        activeBin.getId().getSystemID(), activeBin.getId().getObjectId());
        assertThat(r.statusCode()).isEqualTo(403);
    }

    // ── Wrong password ───────────────────────────────────────────────

    @Test
    void testSearchByAlias_wrongPassword_returns401() {
        Response r = objectApi.searchByAliasRaw("PermAlpha", operatorSystemId, OPERATOR_EMAIL, "WrongPass1!", 20, 0);
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testSearchByType_wrongPassword_returns401() {
        Response r = objectApi.searchByTypeRaw("BIN", operatorSystemId, OPERATOR_EMAIL, "WrongPass1!", 20, 0);
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testGetChildren_wrongPassword_returns401() {
        Response r = io.restassured.RestAssured.given()
                .queryParam("userSystemID", operatorSystemId)
                .queryParam("userEmail", OPERATOR_EMAIL)
                .queryParam("userPassword", "WrongPass1!")
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/objects/{sysId}/{objId}/children",
                        activeBin.getId().getSystemID(), activeBin.getId().getObjectId());
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testGetParents_wrongPassword_returns401() {
        Response r = io.restassured.RestAssured.given()
                .queryParam("userSystemID", operatorSystemId)
                .queryParam("userEmail", OPERATOR_EMAIL)
                .queryParam("userPassword", "WrongPass1!")
                .queryParam("size", 20)
                .queryParam("page", 0)
                .when().get("/objects/{sysId}/{objId}/parents",
                        activeBin.getId().getSystemID(), activeBin.getId().getObjectId());
        assertThat(r.statusCode()).isEqualTo(401);
    }
}
