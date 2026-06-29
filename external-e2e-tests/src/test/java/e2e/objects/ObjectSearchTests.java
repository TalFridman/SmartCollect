package e2e.objects;

import e2e.BaseTest;
import e2e.model.ObjectBody;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class ObjectSearchTests extends BaseTest {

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
    void testSearchByAlias_exactMatch_returnsOneObject() {
        objectApi.createObject(ObjectBody.forCreate("BIN", "UniqueAlias", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);

        List<ObjectBody> results = objectApi.searchByAlias("UniqueAlias", operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getAlias()).isEqualTo("UniqueAlias");
    }

    @Test
    void testSearchByAlias_noMatch_returnsEmptyArray() {
        List<ObjectBody> results = objectApi.searchByAlias("NoSuchAliasXYZ", operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(results).isEmpty();
    }

    @Test
    void testSearchByAlias_partialInput_doesNotMatch() {
        objectApi.createObject(ObjectBody.forCreate("BIN", "FullAliasName", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);

        // Exact match — partial input should not find it
        List<ObjectBody> results = objectApi.searchByAlias("FullAlias", operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(results).isEmpty();
    }

    @Test
    void testSearchByAliasPattern_partialMatch_returnsObjects() {
        objectApi.createObject(ObjectBody.forCreate("BIN", "NorthBin-01", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);
        objectApi.createObject(ObjectBody.forCreate("BIN", "NorthBin-02", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);
        objectApi.createObject(ObjectBody.forCreate("BIN", "SouthBin-01", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);

        List<ObjectBody> results = objectApi.searchByAliasPattern("NorthBin", operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).hasSizeGreaterThanOrEqualTo(2);
        assertThat(results).allMatch(o -> o.getAlias().contains("NorthBin"));
    }

    @Test
    void testSearchByAliasPattern_noMatch_returnsEmptyArray() {
        List<ObjectBody> results = objectApi.searchByAliasPattern("NoMatchPattern99", operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(results).isEmpty();
    }

    @Test
    void testSearchByType_matchingType_returnsOnlyThatType() {
        objectApi.createObject(ObjectBody.forCreate("BIN", "SearchBin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);
        objectApi.createObject(ObjectBody.forCreate("TRUCK", "SearchTruck", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);

        List<ObjectBody> results = objectApi.searchByType("BIN", operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).isNotEmpty();
        assertThat(results).allMatch(o -> "BIN".equals(o.getType()));
    }

    @Test
    void testSearchByType_noMatch_returnsEmptyArray() {
        List<ObjectBody> results = objectApi.searchByType("NONEXISTENTTYPE", operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(results).isEmpty();
    }

    @Test
    void testSearchByStatus_matchingStatus_returnsObjects() {
        objectApi.createObject(ObjectBody.forCreate("BIN", "StatusBin", "FULL", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);
        objectApi.createObject(ObjectBody.forCreate("BIN", "OtherBin", "EMPTY", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);

        List<ObjectBody> results = objectApi.searchByStatus("FULL", operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).isNotEmpty();
        assertThat(results).allMatch(o -> "FULL".equals(o.getStatus()));
    }

    @Test
    void testSearchByLocation_withinDistance_returnsNearby() {
        ObjectBody body = ObjectBody.forCreate("BIN", "LocationBin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        body.setLocation(new e2e.model.Location(32.0, 35.0));
        objectApi.createObject(body, OPERATOR_PASSWORD);

        // 1 degree bounding box around the object's location
        List<ObjectBody> results = objectApi.searchByLocation(32.0, 35.0, 1.0, null,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).isNotEmpty();
    }

    @Test
    void testSearchByLocation_outsideDistance_returnsEmptyArray() {
        ObjectBody body = ObjectBody.forCreate("BIN", "FarBin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        body.setLocation(new e2e.model.Location(32.0, 35.0));
        objectApi.createObject(body, OPERATOR_PASSWORD);

        // Very small bounding box at a completely different location
        List<ObjectBody> results = objectApi.searchByLocation(50.0, 10.0, 0.001, null,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).isEmpty();
    }

    @Test
    void testSearchByAlias_endUserSeesOnlyActiveObjects() {
        objectApi.createObject(ObjectBody.forCreate("BIN", "SharedAlias", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);
        objectApi.createObject(ObjectBody.forCreate("BIN", "SharedAlias", "INACTIVE", false, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);

        List<ObjectBody> results = objectApi.searchByAlias("SharedAlias", endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD, 20, 0);

        assertThat(results).isNotEmpty();
        assertThat(results).allMatch(o -> o.getActive() != null && o.getActive());
    }

    @Test
    void testSearchByType_endUserSeesOnlyActiveObjects() {
        objectApi.createObject(ObjectBody.forCreate("TRUCK", "ActiveTruck", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);
        objectApi.createObject(ObjectBody.forCreate("TRUCK", "InactiveTruck", "INACTIVE", false, operatorSystemId, OPERATOR_EMAIL), OPERATOR_PASSWORD);

        List<ObjectBody> results = objectApi.searchByType("TRUCK", endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD, 20, 0);

        assertThat(results).isNotEmpty();
        assertThat(results).allMatch(o -> o.getActive() != null && o.getActive());
    }
}
