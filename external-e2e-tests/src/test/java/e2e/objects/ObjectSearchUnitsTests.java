package e2e.objects;

import e2e.BaseTest;
import e2e.model.Location;
import e2e.model.ObjectBody;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sprint-4 spec footnote 1: byLocation search is a square around (lat,lng) whose edge is
 * within `distance` units of the point, where units is KM, MILES, or NEUTRAL (default = raw
 * degrees). Verifies ObjectServiceImpl#searchByLocation's unit-conversion math.
 */
public class ObjectSearchUnitsTests extends BaseTest {

    private String operatorSystemId;
    private String endUserSystemId;

    @BeforeEach
    void setUp() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        UserResponse eu = userApi.createUser(
                new UserRequest(ENDUSER_EMAIL, ENDUSER_PASSWORD, ENDUSER_ROLE, ENDUSER_USERNAME, ENDUSER_AVATAR));
        endUserSystemId = eu.getUserId().getSystemID();
    }

    private ObjectBody createAt(String alias, double lat, double lng, boolean active) {
        ObjectBody b = ObjectBody.forCreate("TRUCK", alias, active ? "ACTIVE" : "INACTIVE", active,
                operatorSystemId, OPERATOR_EMAIL);
        b.setLocation(new Location(lat, lng));
        return objectApi.createObject(b, OPERATOR_PASSWORD);
    }

    @Test
    void testSearchByLocation_neutralUnits_pointWellInsideSquare_isFound() {
        ObjectBody near = createAt("Neutral-Near", 32.5, 34.5, true);

        List<ObjectBody> results = objectApi.searchByLocation(32.0, 34.0, 1.0, null,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId()).contains(near.getId().getObjectId());
    }

    @Test
    void testSearchByLocation_neutralUnits_pointFarOutsideSquare_isNotFound() {
        ObjectBody far = createAt("Neutral-Far", 45.0, 34.0, true);

        List<ObjectBody> results = objectApi.searchByLocation(32.0, 34.0, 1.0, null,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId()).doesNotContain(far.getId().getObjectId());
    }

    @Test
    void testSearchByLocation_unitsKM_pointWithinRadius_isFound() {
        // 0.2 degrees latitude ~= 22km, well inside a 50km KM-radius square
        ObjectBody near = createAt("KM-Near", 32.2, 34.0, true);

        List<ObjectBody> results = objectApi.searchByLocation(32.0, 34.0, 50, "KM",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId()).contains(near.getId().getObjectId());
    }

    @Test
    void testSearchByLocation_unitsKM_pointOutsideRadius_isNotFound() {
        // 2.0 degrees latitude ~= 222km, well outside a 50km KM-radius square
        ObjectBody far = createAt("KM-Far", 34.0, 34.0, true);

        List<ObjectBody> results = objectApi.searchByLocation(32.0, 34.0, 50, "KM",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId()).doesNotContain(far.getId().getObjectId());
    }

    @Test
    void testSearchByLocation_unitsMILES_pointWithinRadius_isFound() {
        // 0.2 degrees latitude ~= 22km ~= 13.7mi, inside a 30-mile radius
        ObjectBody near = createAt("MI-Near", 32.2, 34.0, true);

        List<ObjectBody> results = objectApi.searchByLocation(32.0, 34.0, 30, "MILES",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId()).contains(near.getId().getObjectId());
    }

    @Test
    void testSearchByLocation_unitsMILES_pointOutsideRadius_isNotFound() {
        ObjectBody far = createAt("MI-Far", 34.0, 34.0, true);

        List<ObjectBody> results = objectApi.searchByLocation(32.0, 34.0, 30, "MILES",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId()).doesNotContain(far.getId().getObjectId());
    }

    @Test
    void testSearchByLocation_unitsAreCaseInsensitive_lowercaseKmWorks() {
        ObjectBody near = createAt("km-lower-Near", 32.2, 34.0, true);

        List<ObjectBody> results = objectApi.searchByLocation(32.0, 34.0, 50, "km",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId()).contains(near.getId().getObjectId());
    }

    @Test
    void testSearchByLocation_endUser_excludesInactiveObjectWithinRadius() {
        ObjectBody inactive = createAt("Inactive-Near", 32.2, 34.0, false);

        List<ObjectBody> results = objectApi.searchByLocation(32.0, 34.0, 50, "KM",
                endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId()).doesNotContain(inactive.getId().getObjectId());
    }

    @Test
    void testSearchByLocation_operator_includesInactiveObjectWithinRadius() {
        ObjectBody inactive = createAt("Inactive-Near-Op", 32.2, 34.0, false);

        List<ObjectBody> results = objectApi.searchByLocation(32.0, 34.0, 50, "KM",
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(results).extracting(o -> o.getId().getObjectId()).contains(inactive.getId().getObjectId());
    }
}
