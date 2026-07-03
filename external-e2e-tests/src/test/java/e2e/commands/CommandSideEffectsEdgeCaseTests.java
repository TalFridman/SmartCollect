package e2e.commands;

import e2e.BaseTest;
import e2e.model.CommandBody;
import e2e.model.ObjectBody;
import e2e.model.ObjectChildId;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class CommandSideEffectsEdgeCaseTests extends BaseTest {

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

    private ObjectBody create(String type, Map<String, Object> details) {
        ObjectBody b = ObjectBody.forCreate(type, type + "-edge", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        b.setObjectDetails(details);
        return objectApi.createObject(b, OPERATOR_PASSWORD);
    }

    private void bind(ObjectBody parent, ObjectBody child) {
        objectApi.bindObjects(parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
    }

    private ObjectBody refetch(ObjectBody obj) {
        return objectApi.getObject(obj.getId().getSystemID(), obj.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
    }

    @Test
    void testBinErrorReported_routeWithNoBinIdsKey_doesNotThrow() {
        ObjectBody route = create("ROUTE", new HashMap<>());
        ObjectBody bin = create("BIN", new HashMap<>());
        bind(route, bin);

        CommandBody req = CommandBody.forInvoke("BinErrorReported", endUserSystemId, ENDUSER_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(), Map.of("errorType", "jammed"));
        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);

        assertThat(r.statusCode()).isEqualTo(200);
    }

    @Test
    void testTruckArrivedAtDepot_onTruckWithNoAssociatedRoute_onlyUpdatesTruck() {
        ObjectBody truck = create("TRUCK", new HashMap<>());

        CommandBody req = CommandBody.forInvoke("TruckArrivedAtDepot", endUserSystemId, ENDUSER_EMAIL,
                truck.getId().getSystemID(), truck.getId().getObjectId(), Map.of("arrivedAt", "2026-04-01T00:00:00Z"));
        commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        ObjectBody truckAfter = refetch(truck);
        assertThat(truckAfter.getObjectDetails().get("status")).isEqualTo("returning");
    }

    @Test
    void testBinCollected_collectedWeightAsInteger_convertsCorrectly() {
        ObjectBody truck = create("TRUCK", new HashMap<>(Map.of("currentLoad", 0)));
        ObjectBody route = create("ROUTE", new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));
        ObjectBody bin = create("BIN", new HashMap<>());
        bind(route, bin);

        CommandBody req = CommandBody.forInvoke("BinCollected", endUserSystemId, ENDUSER_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(),
                Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 7));
        commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        ObjectBody truckAfter = refetch(truck);
        assertThat(((Number) truckAfter.getObjectDetails().get("currentLoad")).doubleValue()).isEqualTo(7.0);
    }

    @Test
    void testBinCollected_collectedWeightAsNonNumericString_treatedAsZero() {
        ObjectBody truck = create("TRUCK", new HashMap<>(Map.of("currentLoad", 0)));
        ObjectBody route = create("ROUTE", new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));
        ObjectBody bin = create("BIN", new HashMap<>());
        bind(route, bin);

        CommandBody req = CommandBody.forInvoke("BinCollected", endUserSystemId, ENDUSER_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(),
                Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", "heavy"));
        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(200);

        ObjectBody truckAfter = refetch(truck);
        assertThat(((Number) truckAfter.getObjectDetails().get("currentLoad")).doubleValue()).isEqualTo(0.0);
    }

    @Test
    void testBinErrorReported_asOperator_returns403() {
        ObjectBody bin = create("BIN", new HashMap<>());
        CommandBody req = CommandBody.forInvoke("BinErrorReported", operatorSystemId, OPERATOR_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(), Map.of("errorType", "jammed"));
        Response r = commandApi.invokeCommandRaw(req, OPERATOR_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testTruckArrivedAtDepot_asAdmin_returns403() {
        ObjectBody truck = create("TRUCK", new HashMap<>());
        CommandBody req = CommandBody.forInvoke("TruckArrivedAtDepot", adminSystemId, ADMIN_EMAIL,
                truck.getId().getSystemID(), truck.getId().getObjectId(), Map.of("arrivedAt", "2026-01-01T00:00:00Z"));
        Response r = commandApi.invokeCommandRaw(req, ADMIN_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testBinCollected_targetObjectDoesNotExist_returns404() {
        CommandBody req = CommandBody.forInvoke("BinCollected", endUserSystemId, ENDUSER_EMAIL,
                SYSTEM_ID, "no-such-bin", Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 1));
        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(404);
    }

    @Test
    void testBinErrorReported_missingErrorTypeAttribute_setsNullErrorStatus() {
        ObjectBody route = create("ROUTE", new HashMap<>());
        ObjectBody bin = create("BIN", new HashMap<>());
        bind(route, bin);

        CommandBody req = CommandBody.forInvoke("BinErrorReported", endUserSystemId, ENDUSER_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(), Map.of());
        commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        ObjectBody binAfter = refetch(bin);
        assertThat(binAfter.getObjectDetails().get("errorStatus")).isNull();
        assertThat(binAfter.getObjectDetails().get("status")).isEqualTo("maintenance");
    }
}
