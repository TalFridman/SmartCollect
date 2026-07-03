package e2e.objects;

import e2e.BaseTest;
import e2e.model.ObjectBody;
import e2e.model.ObjectChildId;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * ObjectEntity's self-referential many-to-many relation supports arbitrary parent/child
 * hierarchies between Bins, Trucks and Routes (per architecture notes) — the server does not
 * restrict binding by type combination.
 */
public class ObjectRelationshipHierarchyTests extends BaseTest {

    private String operatorSystemId;

    @BeforeEach
    void setUp() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();
    }

    private ObjectBody create(String type, String alias) {
        return objectApi.createObject(
                ObjectBody.forCreate(type, alias, "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    private void bind(ObjectBody parent, ObjectBody child) {
        objectApi.bindObjects(parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
    }

    @Test
    void testBind_truckAsParentOfBin_isAllowed() {
        ObjectBody truck = create("TRUCK", "HierTruck1");
        ObjectBody bin = create("BIN", "HierBin1");
        bind(truck, bin);

        List<ObjectBody> children = objectApi.getChildren(truck.getId().getSystemID(), truck.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(children).extracting(o -> o.getId().getObjectId()).contains(bin.getId().getObjectId());
    }

    @Test
    void testBind_binAsParentOfRoute_isAllowed() {
        ObjectBody bin = create("BIN", "HierBin2");
        ObjectBody route = create("ROUTE", "HierRoute1");
        bind(bin, route);

        List<ObjectBody> children = objectApi.getChildren(bin.getId().getSystemID(), bin.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(children).extracting(o -> o.getId().getObjectId()).contains(route.getId().getObjectId());
    }

    @Test
    void testBind_threeLevelChain_grandparentDoesNotDirectlyIncludeGrandchildInChildren() {
        ObjectBody route = create("ROUTE", "ChainRoute");
        ObjectBody truck = create("TRUCK", "ChainTruck");
        ObjectBody bin = create("BIN", "ChainBin");
        bind(route, truck);
        bind(truck, bin);

        List<ObjectBody> routeChildren = objectApi.getChildren(route.getId().getSystemID(), route.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(routeChildren).extracting(o -> o.getId().getObjectId())
                .contains(truck.getId().getObjectId())
                .doesNotContain(bin.getId().getObjectId());
    }

    @Test
    void testBind_threeLevelChain_middleObjectHasBothAParentAndAChild() {
        ObjectBody route = create("ROUTE", "ChainRoute2");
        ObjectBody truck = create("TRUCK", "ChainTruck2");
        ObjectBody bin = create("BIN", "ChainBin2");
        bind(route, truck);
        bind(truck, bin);

        List<ObjectBody> truckParents = objectApi.getParents(truck.getId().getSystemID(), truck.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        List<ObjectBody> truckChildren = objectApi.getChildren(truck.getId().getSystemID(), truck.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(truckParents).extracting(o -> o.getId().getObjectId()).contains(route.getId().getObjectId());
        assertThat(truckChildren).extracting(o -> o.getId().getObjectId()).contains(bin.getId().getObjectId());
    }

    @Test
    void testBind_sameParentDifferentChildTypes_allChildrenReturned() {
        ObjectBody route = create("ROUTE", "MixedRoute");
        ObjectBody bin = create("BIN", "MixedBin");
        ObjectBody truck = create("TRUCK", "MixedTruck");
        bind(route, bin);
        bind(route, truck);

        List<ObjectBody> children = objectApi.getChildren(route.getId().getSystemID(), route.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(children).extracting(o -> o.getId().getObjectId())
                .contains(bin.getId().getObjectId(), truck.getId().getObjectId());
        assertThat(children).extracting(ObjectBody::getType).contains("BIN", "TRUCK");
    }

    @Test
    void testGetChildren_returnedObjectsPreserveTheirOwnAttributes() {
        ObjectBody route = create("ROUTE", "AttrRoute");
        ObjectBody bin = create("BIN", "AttrBin");
        bind(route, bin);

        List<ObjectBody> children = objectApi.getChildren(route.getId().getSystemID(), route.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        ObjectBody fetchedChild = children.stream()
                .filter(o -> o.getId().getObjectId().equals(bin.getId().getObjectId()))
                .findFirst().orElseThrow();
        assertThat(fetchedChild.getAlias()).isEqualTo("AttrBin");
        assertThat(fetchedChild.getType()).isEqualTo("BIN");
    }
}
