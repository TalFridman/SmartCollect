package e2e.pagination;

import e2e.BaseTest;
import e2e.model.ObjectBody;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static e2e.TestConstants.*;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Boundary behavior of the size/page query parameters. Spring Data's PageRequest.of()
 * throws IllegalArgumentException for size &lt; 1 or page &lt; 0, which (there being no
 * global @ControllerAdvice in this project) surfaces to clients as a plain 500 rather than
 * a 400. These tests document the server's actual, verified behavior.
 */
public class PaginationBoundaryTests extends BaseTest {

    private String operatorSystemId;

    @BeforeEach
    void setUp() {
        UserResponse op = userApi.createUser(
                new UserRequest(OPERATOR_EMAIL, OPERATOR_PASSWORD, OPERATOR_ROLE, OPERATOR_USERNAME, OPERATOR_AVATAR));
        operatorSystemId = op.getUserId().getSystemID();

        objectApi.createObject(
                ObjectBody.forCreate("BIN", "PageBin1", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        objectApi.createObject(
                ObjectBody.forCreate("BIN", "PageBin2", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
    }

    private Response getAllObjectsWithParams(int size, int page) {
        return given()
                .queryParam("userSystemID", operatorSystemId)
                .queryParam("userEmail", OPERATOR_EMAIL)
                .queryParam("userPassword", OPERATOR_PASSWORD)
                .queryParam("size", size)
                .queryParam("page", page)
                .when().get("/objects");
    }

    @Test
    void testGetAllObjects_sizeZero_returns500() {
        Response r = getAllObjectsWithParams(0, 0);
        assertThat(r.statusCode()).isEqualTo(500);
    }

    @Test
    void testGetAllObjects_negativeSize_returns500() {
        Response r = getAllObjectsWithParams(-1, 0);
        assertThat(r.statusCode()).isEqualTo(500);
    }

    @Test
    void testGetAllObjects_negativePage_returns500() {
        Response r = getAllObjectsWithParams(5, -1);
        assertThat(r.statusCode()).isEqualTo(500);
    }

    @Test
    void testGetAllObjects_pageFarBeyondData_returnsEmptyArray() {
        Response r = getAllObjectsWithParams(20, 999);
        assertThat(r.statusCode()).isEqualTo(200);
        assertThat(r.jsonPath().getList("$")).isEmpty();
    }

    @Test
    void testGetAllObjects_sizeOne_returnsExactlyOneItem() {
        List<ObjectBody> page = objectApi.getAllObjects(operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 1, 0);
        assertThat(page).hasSize(1);
    }

    @Test
    void testGetAllObjects_sizeLargerThanDataset_returnsAllAvailable() {
        List<ObjectBody> page = objectApi.getAllObjects(operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 1000, 0);
        assertThat(page).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void testGetAllObjects_consecutivePages_areDisjointAndStable() {
        List<ObjectBody> page0 = objectApi.getAllObjects(operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 1, 0);
        List<ObjectBody> page1 = objectApi.getAllObjects(operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 1, 1);

        assertThat(page0).hasSize(1);
        assertThat(page1).hasSize(1);
        assertThat(page0.get(0).getId().getObjectId()).isNotEqualTo(page1.get(0).getId().getObjectId());
    }

    @Test
    void testSearchByType_sizeZero_returns500() {
        Response r = objectApi.searchByTypeRaw("BIN", operatorSystemId, OPERATOR_EMAIL, OPERATOR_PASSWORD, 0, 0);
        assertThat(r.statusCode()).isEqualTo(500);
    }

    @Test
    void testAdminGetAllUsers_negativePage_returns500() {
        Response r = given()
                .queryParam("userSystemID", adminSystemId)
                .queryParam("userEmail", ADMIN_EMAIL)
                .queryParam("userPassword", ADMIN_PASSWORD)
                .queryParam("size", 5)
                .queryParam("page", -1)
                .when().get("/admin/users");
        assertThat(r.statusCode()).isEqualTo(500);
    }

    @Test
    void testGetChildren_sizeZero_returns500() {
        ObjectBody parent = objectApi.createObject(
                ObjectBody.forCreate("ROUTE", "PageRoute", "ACTIVE", true, operatorSystemId, OPERATOR_EMAIL),
                OPERATOR_PASSWORD);
        Response r = given()
                .queryParam("userSystemID", operatorSystemId)
                .queryParam("userEmail", OPERATOR_EMAIL)
                .queryParam("userPassword", OPERATOR_PASSWORD)
                .queryParam("size", 0)
                .queryParam("page", 0)
                .when().get("/objects/{sysId}/{objId}/children",
                        parent.getId().getSystemID(), parent.getId().getObjectId());
        assertThat(r.statusCode()).isEqualTo(500);
    }
}
