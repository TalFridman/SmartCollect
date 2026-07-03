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

public class ObjectBindingTests extends BaseTest {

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

    private ObjectBody createRoute(String alias) {
        return objectApi.createObject(
                ObjectBody.forCreate("ROUTE", alias, "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    private ObjectBody createBin(String alias) {
        return objectApi.createObject(
                ObjectBody.forCreate("BIN", alias, "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    @Test
    void testBind_asEndUser_returns403() {
        ObjectBody parent = createRoute("R-EU");
        ObjectBody child = createBin("B-EU");
        Response r = objectApi.bindObjectsRaw(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId()),
                endUserSystemId, ENDUSER_EMAIL, ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testBind_asAdmin_returns403() {
        ObjectBody parent = createRoute("R-Adm");
        ObjectBody child = createBin("B-Adm");
        Response r = objectApi.bindObjectsRaw(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId()),
                adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(403);
    }

    @Test
    void testBind_wrongPassword_returns401() {
        ObjectBody parent = createRoute("R-WP");
        ObjectBody child = createBin("B-WP");
        Response r = objectApi.bindObjectsRaw(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, "WrongPass1!");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testBind_nonExistentParent_returns404() {
        ObjectBody child = createBin("B-NoParent");
        Response r = objectApi.bindObjectsRaw(
                SYSTEM_ID, "no-such-parent",
                ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(404);
    }

    @Test
    void testBind_nonExistentChild_returns404() {
        ObjectBody parent = createRoute("R-NoChild");
        Response r = objectApi.bindObjectsRaw(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(SYSTEM_ID, "no-such-child"),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(404);
    }

    @Test
    void testBind_sameChildTwice_doesNotDuplicateInChildrenList() {
        ObjectBody parent = createRoute("R-Dup");
        ObjectBody child = createBin("B-Dup");
        ObjectChildId childRef = ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId());

        objectApi.bindObjects(parent.getId().getSystemID(), parent.getId().getObjectId(), childRef,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        objectApi.bindObjects(parent.getId().getSystemID(), parent.getId().getObjectId(), childRef,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        List<ObjectBody> children = objectApi.getChildren(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(children).filteredOn(o -> o.getId().getObjectId().equals(child.getId().getObjectId())).hasSize(1);
    }

    @Test
    void testBind_multipleChildren_allReturnedByGetChildren() {
        ObjectBody parent = createRoute("R-Multi");
        ObjectBody child1 = createBin("B-Multi1");
        ObjectBody child2 = createBin("B-Multi2");

        objectApi.bindObjects(parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(child1.getId().getSystemID(), child1.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        objectApi.bindObjects(parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(child2.getId().getSystemID(), child2.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        List<ObjectBody> children = objectApi.getChildren(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(children).extracting(o -> o.getId().getObjectId())
                .contains(child1.getId().getObjectId(), child2.getId().getObjectId());
    }

    @Test
    void testBind_childUnderTwoParents_bothReturnedByGetParents() {
        ObjectBody parent1 = createRoute("R-Parent1");
        ObjectBody parent2 = createRoute("R-Parent2");
        ObjectBody child = createBin("B-TwoParents");
        ObjectChildId childRef = ObjectChildId.of(child.getId().getSystemID(), child.getId().getObjectId());

        objectApi.bindObjects(parent1.getId().getSystemID(), parent1.getId().getObjectId(), childRef,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        objectApi.bindObjects(parent2.getId().getSystemID(), parent2.getId().getObjectId(), childRef,
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        List<ObjectBody> parents = objectApi.getParents(
                child.getId().getSystemID(), child.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);

        assertThat(parents).extracting(o -> o.getId().getObjectId())
                .contains(parent1.getId().getObjectId(), parent2.getId().getObjectId());
    }

    @Test
    void testGetChildren_unboundParent_returnsEmptyList() {
        ObjectBody parent = createRoute("R-NoChildren");
        List<ObjectBody> children = objectApi.getChildren(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(children).isEmpty();
    }

    @Test
    void testGetParents_unboundChild_returnsEmptyList() {
        ObjectBody child = createBin("B-NoParents");
        List<ObjectBody> parents = objectApi.getParents(
                child.getId().getSystemID(), child.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 20, 0);
        assertThat(parents).isEmpty();
    }

    @Test
    void testGetChildren_pageSizeOne_returnsExactlyOneItem() {
        ObjectBody parent = createRoute("R-PageSize");
        ObjectBody child1 = createBin("B-Page1");
        ObjectBody child2 = createBin("B-Page2");
        objectApi.bindObjects(parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(child1.getId().getSystemID(), child1.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);
        objectApi.bindObjects(parent.getId().getSystemID(), parent.getId().getObjectId(),
                ObjectChildId.of(child2.getId().getSystemID(), child2.getId().getObjectId()),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD);

        List<ObjectBody> page = objectApi.getChildren(
                parent.getId().getSystemID(), parent.getId().getObjectId(),
                operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 1, 0);

        assertThat(page).hasSize(1);
    }
}
