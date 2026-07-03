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
import java.util.List;
import java.util.Map;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies CommandServiceImpl#applyCommandEffects side effects for BinCollected,
 * BinErrorReported and TruckArrivedAtDepot, as described in the project architecture notes.
 */
public class CommandSideEffectsTests extends BaseTest {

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

    private ObjectBody createTruck(Map<String, Object> details) {
        ObjectBody b = ObjectBody.forCreate("TRUCK", "Truck", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        b.setObjectDetails(details);
        return objectApi.createObject(b, OPERATOR_PASSWORD);
    }

    private ObjectBody createRoute(Map<String, Object> details) {
        ObjectBody b = ObjectBody.forCreate("ROUTE", "Route", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        b.setObjectDetails(details);
        return objectApi.createObject(b, OPERATOR_PASSWORD);
    }

    private ObjectBody createBin(Map<String, Object> details) {
        ObjectBody b = ObjectBody.forCreate("BIN", "Bin", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL);
        b.setObjectDetails(details);
        return objectApi.createObject(b, OPERATOR_PASSWORD);
    }

    private void bindParentChild(ObjectBody parent, ObjectBody child) {
        objectApi.bindObjects(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
    }

    private ObjectBody refetch(ObjectBody obj) {
        return objectApi.getObject(obj.getId().getSystemID(), obj.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
    }

    private List<CommandBody> invokeBinCollected(ObjectBody bin, Map<String, Object> attrs) {
        CommandBody req = CommandBody.forInvoke("BinCollected", endUserSystemId, ENDUSER_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(), attrs);
        return commandApi.invokeCommand(req, ENDUSER_PASSWORD);
    }

    private List<CommandBody> invokeBinErrorReported(ObjectBody bin, Map<String, Object> attrs) {
        CommandBody req = CommandBody.forInvoke("BinErrorReported", endUserSystemId, ENDUSER_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(), attrs);
        return commandApi.invokeCommand(req, ENDUSER_PASSWORD);
    }

    private List<CommandBody> invokeTruckArrivedAtDepot(ObjectBody target, Map<String, Object> attrs) {
        CommandBody req = CommandBody.forInvoke("TruckArrivedAtDepot", endUserSystemId, ENDUSER_EMAIL,
                target.getId().getSystemID(), target.getId().getObjectId(), attrs);
        return commandApi.invokeCommand(req, ENDUSER_PASSWORD);
    }

    // ── BinCollected ─────────────────────────────────────────────────────

    @Test
    void testBinCollected_resetsFillLevelToZero() {
        ObjectBody truck = createTruck(new HashMap<>(Map.of("currentLoad", 0, "collectedCount", 0)));
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 80)));
        bindParentChild(route, bin);

        invokeBinCollected(bin, Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 12.5));

        ObjectBody binAfter = refetch(bin);
        assertThat(binAfter.getObjectDetails().get("fillLevel")).isEqualTo(0);
    }

    @Test
    void testBinCollected_setsLastCollectedTimestamp() {
        ObjectBody truck = createTruck(new HashMap<>());
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 50)));
        bindParentChild(route, bin);

        invokeBinCollected(bin, Map.of("collectedAt", "2026-02-02T10:00:00Z", "collectedWeight", 5));

        ObjectBody binAfter = refetch(bin);
        assertThat(binAfter.getObjectDetails().get("lastCollected")).isEqualTo("2026-02-02T10:00:00Z");
    }

    @Test
    void testBinCollected_clearsPreviousErrorStatus() {
        ObjectBody truck = createTruck(new HashMap<>());
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 90, "errorStatus", "jammed")));
        bindParentChild(route, bin);

        invokeBinCollected(bin, Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 1));

        ObjectBody binAfter = refetch(bin);
        assertThat(binAfter.getObjectDetails().get("errorStatus")).isNull();
    }

    @Test
    void testBinCollected_addsBinToRouteCompletedBinIds() {
        ObjectBody truck = createTruck(new HashMap<>());
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 70)));
        bindParentChild(route, bin);

        invokeBinCollected(bin, Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 3));

        ObjectBody routeAfter = refetch(route);
        @SuppressWarnings("unchecked")
        List<Object> completedBinIds = (List<Object>) routeAfter.getObjectDetails().get("completedBinIds");
        assertThat(completedBinIds).contains(bin.getId().getObjectId());
    }

    @Test
    void testBinCollected_secondCollectionDoesNotDuplicateInCompletedBinIds() {
        ObjectBody truck = createTruck(new HashMap<>());
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 70)));
        bindParentChild(route, bin);

        invokeBinCollected(bin, Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 3));
        invokeBinCollected(bin, Map.of("collectedAt", "2026-01-02T00:00:00Z", "collectedWeight", 4));

        ObjectBody routeAfter = refetch(route);
        @SuppressWarnings("unchecked")
        List<Object> completedBinIds = (List<Object>) routeAfter.getObjectDetails().get("completedBinIds");
        assertThat(completedBinIds).filteredOn(id -> id.equals(bin.getId().getObjectId())).hasSize(1);
    }

    @Test
    void testBinCollected_incrementsTruckLoadAndCollectedCount() {
        ObjectBody truck = createTruck(new HashMap<>(Map.of("currentLoad", 0, "collectedCount", 0)));
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 60)));
        bindParentChild(route, bin);

        invokeBinCollected(bin, Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 12.5));

        ObjectBody truckAfter = refetch(truck);
        assertThat(((Number) truckAfter.getObjectDetails().get("currentLoad")).doubleValue()).isEqualTo(12.5);
        assertThat(((Number) truckAfter.getObjectDetails().get("collectedCount")).longValue()).isEqualTo(1);
    }

    @Test
    void testBinCollected_accumulatesTruckLoadAcrossMultipleBins() {
        ObjectBody truck = createTruck(new HashMap<>(Map.of("currentLoad", 0, "collectedCount", 0)));
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));
        ObjectBody binA = createBin(new HashMap<>(Map.of("fillLevel", 60)));
        ObjectBody binB = createBin(new HashMap<>(Map.of("fillLevel", 40)));
        bindParentChild(route, binA);
        bindParentChild(route, binB);

        invokeBinCollected(binA, Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 10));
        invokeBinCollected(binB, Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 6));

        ObjectBody truckAfter = refetch(truck);
        assertThat(((Number) truckAfter.getObjectDetails().get("currentLoad")).doubleValue()).isEqualTo(16.0);
        assertThat(((Number) truckAfter.getObjectDetails().get("collectedCount")).longValue()).isEqualTo(2);
    }

    @Test
    void testBinCollected_missingWeightAttribute_defaultsToZeroLoadContribution() {
        ObjectBody truck = createTruck(new HashMap<>(Map.of("currentLoad", 0, "collectedCount", 0)));
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 60)));
        bindParentChild(route, bin);

        invokeBinCollected(bin, Map.of("collectedAt", "2026-01-01T00:00:00Z"));

        ObjectBody truckAfter = refetch(truck);
        assertThat(((Number) truckAfter.getObjectDetails().get("currentLoad")).doubleValue()).isEqualTo(0.0);
        assertThat(((Number) truckAfter.getObjectDetails().get("collectedCount")).longValue()).isEqualTo(1);
    }

    @Test
    void testBinCollected_nullAttributes_stillSucceedsAndResetsFillLevel() {
        ObjectBody truck = createTruck(new HashMap<>());
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 60)));
        bindParentChild(route, bin);

        List<CommandBody> result = invokeBinCollected(bin, null);
        assertThat(result).hasSize(1);

        ObjectBody binAfter = refetch(bin);
        assertThat(binAfter.getObjectDetails().get("fillLevel")).isEqualTo(0);
    }

    @Test
    void testBinCollected_binNotBoundToAnyRoute_returns400() {
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 60)));

        CommandBody req = CommandBody.forInvoke("BinCollected", endUserSystemId, ENDUSER_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(),
                Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 5));
        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);

        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testBinCollected_routeWithoutAssignedTruck_returns400() {
        ObjectBody route = createRoute(new HashMap<>());
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 60)));
        bindParentChild(route, bin);

        CommandBody req = CommandBody.forInvoke("BinCollected", endUserSystemId, ENDUSER_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(),
                Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 5));
        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);

        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testBinCollected_assignedTruckDoesNotExist_returns400() {
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", "does-not-exist-uuid")));
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 60)));
        bindParentChild(route, bin);

        CommandBody req = CommandBody.forInvoke("BinCollected", endUserSystemId, ENDUSER_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(),
                Map.of("collectedAt", "2026-01-01T00:00:00Z", "collectedWeight", 5));
        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);

        assertThat(r.statusCode()).isEqualTo(400);
    }

    // ── BinErrorReported ─────────────────────────────────────────────────

    @Test
    void testBinErrorReported_setsMaintenanceStatusInObjectDetails() {
        ObjectBody route = createRoute(new HashMap<>());
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 30)));
        bindParentChild(route, bin);

        invokeBinErrorReported(bin, Map.of("errorType", "jammed"));

        ObjectBody binAfter = refetch(bin);
        assertThat(binAfter.getObjectDetails().get("status")).isEqualTo("maintenance");
    }

    @Test
    void testBinErrorReported_setsErrorStatusAttribute() {
        ObjectBody route = createRoute(new HashMap<>());
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 30)));
        bindParentChild(route, bin);

        invokeBinErrorReported(bin, Map.of("errorType", "sensor_failure"));

        ObjectBody binAfter = refetch(bin);
        assertThat(binAfter.getObjectDetails().get("errorStatus")).isEqualTo("sensor_failure");
    }

    @Test
    void testBinErrorReported_removesBinFromRouteBinIds() {
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 30)));
        ObjectBody route = createRoute(new HashMap<>(
                Map.of("binIds", List.of(bin.getId().getObjectId(), "other-bin-id"))));
        bindParentChild(route, bin);

        invokeBinErrorReported(bin, Map.of("errorType", "jammed"));

        ObjectBody routeAfter = refetch(route);
        @SuppressWarnings("unchecked")
        List<Object> binIds = (List<Object>) routeAfter.getObjectDetails().get("binIds");
        assertThat(binIds).doesNotContain(bin.getId().getObjectId()).contains("other-bin-id");
    }

    @Test
    void testBinErrorReported_removesBinFromRouteCompletedBinIds() {
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 30)));
        ObjectBody route = createRoute(new HashMap<>(
                Map.of("completedBinIds", List.of(bin.getId().getObjectId()))));
        bindParentChild(route, bin);

        invokeBinErrorReported(bin, Map.of("errorType", "jammed"));

        ObjectBody routeAfter = refetch(route);
        @SuppressWarnings("unchecked")
        List<Object> completedBinIds = (List<Object>) routeAfter.getObjectDetails().get("completedBinIds");
        assertThat(completedBinIds).doesNotContain(bin.getId().getObjectId());
    }

    @Test
    void testBinErrorReported_binNotBoundToAnyRoute_returns400() {
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 30)));

        CommandBody req = CommandBody.forInvoke("BinErrorReported", endUserSystemId, ENDUSER_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(), Map.of("errorType", "jammed"));
        Response r = commandApi.invokeCommandRaw(req, ENDUSER_PASSWORD);

        assertThat(r.statusCode()).isEqualTo(400);
    }

    // ── TruckArrivedAtDepot ──────────────────────────────────────────────

    @Test
    void testTruckArrivedAtDepot_onRoute_setsRouteStatusReturning() {
        ObjectBody truck = createTruck(new HashMap<>());
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));

        invokeTruckArrivedAtDepot(route, Map.of("arrivedAt", "2026-03-03T08:00:00Z"));

        ObjectBody routeAfter = refetch(route);
        assertThat(routeAfter.getObjectDetails().get("status")).isEqualTo("returning");
        assertThat(routeAfter.getObjectDetails().get("completedAt")).isEqualTo("2026-03-03T08:00:00Z");
    }

    @Test
    void testTruckArrivedAtDepot_onRoute_alsoSetsTruckStatusReturning() {
        ObjectBody truck = createTruck(new HashMap<>());
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));

        invokeTruckArrivedAtDepot(route, Map.of("arrivedAt", "2026-03-03T08:00:00Z"));

        ObjectBody truckAfter = refetch(truck);
        assertThat(truckAfter.getObjectDetails().get("status")).isEqualTo("returning");
    }

    @Test
    void testTruckArrivedAtDepot_onTruck_findsAssociatedRouteAndUpdatesBoth() {
        ObjectBody truck = createTruck(new HashMap<>());
        ObjectBody route = createRoute(new HashMap<>(Map.of("assignedTruckId", truck.getId().getObjectId())));

        invokeTruckArrivedAtDepot(truck, Map.of("arrivedAt", "2026-03-04T09:00:00Z"));

        ObjectBody routeAfter = refetch(route);
        ObjectBody truckAfter = refetch(truck);
        assertThat(routeAfter.getObjectDetails().get("status")).isEqualTo("returning");
        assertThat(truckAfter.getObjectDetails().get("status")).isEqualTo("returning");
    }

    @Test
    void testTruckArrivedAtDepot_onRouteWithoutAssignedTruck_onlyUpdatesRoute() {
        ObjectBody route = createRoute(new HashMap<>());

        List<CommandBody> result = invokeTruckArrivedAtDepot(route, Map.of("arrivedAt", "2026-03-05T09:00:00Z"));
        assertThat(result).hasSize(1);

        ObjectBody routeAfter = refetch(route);
        assertThat(routeAfter.getObjectDetails().get("status")).isEqualTo("returning");
    }

    // ── Unknown commands ─────────────────────────────────────────────────

    @Test
    void testUnknownCommand_appliesNoSideEffects() {
        ObjectBody bin = createBin(new HashMap<>(Map.of("fillLevel", 55)));

        CommandBody req = CommandBody.forInvoke("PingBin", endUserSystemId, ENDUSER_EMAIL,
                bin.getId().getSystemID(), bin.getId().getObjectId(), Map.of("ping", true));
        List<CommandBody> invoked = commandApi.invokeCommand(req, ENDUSER_PASSWORD);

        assertThat(invoked).hasSize(1);
        ObjectBody binAfter = refetch(bin);
        assertThat(binAfter.getObjectDetails().get("fillLevel")).isEqualTo(55);
    }
}
