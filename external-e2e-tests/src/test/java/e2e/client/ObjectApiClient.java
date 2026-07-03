package e2e.client;

import e2e.model.ObjectBody;
import e2e.model.ObjectChildId;
import io.restassured.response.Response;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;

public class ObjectApiClient {

    public ObjectBody createObject(ObjectBody body, String userPassword) {
        return given()
                .queryParam("userPassword", userPassword)
                .body(body)
                .when().post("/objects")
                .then().statusCode(200)
                .extract().as(ObjectBody.class);
    }

    public Response createObjectRaw(ObjectBody body, String userPassword) {
        return given()
                .queryParam("userPassword", userPassword)
                .body(body)
                .when().post("/objects");
    }

    public ObjectBody getObject(String sysId, String objId,
                                String userSystemId, String userEmail, String userPassword) {
        return given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .when().get("/objects/{sysId}/{objId}", sysId, objId)
                .then().statusCode(200)
                .extract().as(ObjectBody.class);
    }

    public Response getObjectRaw(String sysId, String objId,
                                 String userSystemId, String userEmail, String userPassword) {
        return given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .when().get("/objects/{sysId}/{objId}", sysId, objId);
    }

    public void updateObject(String sysId, String objId, ObjectBody update,
                             String userSystemId, String userEmail, String userPassword) {
        given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .body(update)
                .when().put("/objects/{sysId}/{objId}", sysId, objId)
                .then().statusCode(200);
    }

    public Response updateObjectRaw(String sysId, String objId, ObjectBody update,
                                    String userSystemId, String userEmail, String userPassword) {
        return given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .body(update)
                .when().put("/objects/{sysId}/{objId}", sysId, objId);
    }

    public List<ObjectBody> getAllObjects(String userSystemId, String userEmail, String userPassword,
                                         int size, int page) {
        return Arrays.asList(
                given()
                        .queryParam("userSystemID", userSystemId)
                        .queryParam("userEmail", userEmail)
                        .queryParam("userPassword", userPassword)
                        .queryParam("size", size)
                        .queryParam("page", page)
                        .when().get("/objects")
                        .then().statusCode(200)
                        .extract().as(ObjectBody[].class));
    }

    public Response getAllObjectsRaw(String userSystemId, String userEmail, String userPassword) {
        return given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .when().get("/objects");
    }

    public void bindObjects(String parentSysId, String parentObjId, ObjectChildId child,
                            String userSystemId, String userEmail, String userPassword) {
        given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .body(child)
                .when().put("/objects/{parentSysId}/{parentObjId}/children", parentSysId, parentObjId)
                .then().statusCode(200);
    }

    public List<ObjectBody> getChildren(String parentSysId, String parentObjId,
                                        String userSystemId, String userEmail, String userPassword,
                                        int size, int page) {
        return Arrays.asList(
                given()
                        .queryParam("userSystemID", userSystemId)
                        .queryParam("userEmail", userEmail)
                        .queryParam("userPassword", userPassword)
                        .queryParam("size", size)
                        .queryParam("page", page)
                        .when().get("/objects/{parentSysId}/{parentObjId}/children", parentSysId, parentObjId)
                        .then().statusCode(200)
                        .extract().as(ObjectBody[].class));
    }

    public Response getChildrenRaw(String parentSysId, String parentObjId,
                                   String userSystemId, String userEmail, String userPassword) {
        return given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .when().get("/objects/{parentSysId}/{parentObjId}/children", parentSysId, parentObjId);
    }

    public List<ObjectBody> getParents(String childSysId, String childObjId,
                                       String userSystemId, String userEmail, String userPassword,
                                       int size, int page) {
        return Arrays.asList(
                given()
                        .queryParam("userSystemID", userSystemId)
                        .queryParam("userEmail", userEmail)
                        .queryParam("userPassword", userPassword)
                        .queryParam("size", size)
                        .queryParam("page", page)
                        .when().get("/objects/{childSysId}/{childObjId}/parents", childSysId, childObjId)
                        .then().statusCode(200)
                        .extract().as(ObjectBody[].class));
    }

    public Response getParentsRaw(String childSysId, String childObjId,
                                  String userSystemId, String userEmail, String userPassword) {
        return given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .when().get("/objects/{childSysId}/{childObjId}/parents", childSysId, childObjId);
    }

    public List<ObjectBody> searchByAlias(String alias, String userSystemId, String userEmail,
                                          String userPassword, int size, int page) {
        return Arrays.asList(
                given()
                        .queryParam("userSystemID", userSystemId)
                        .queryParam("userEmail", userEmail)
                        .queryParam("userPassword", userPassword)
                        .queryParam("size", size)
                        .queryParam("page", page)
                        .when().get("/objects/search/byAlias/{alias}", alias)
                        .then().statusCode(200)
                        .extract().as(ObjectBody[].class));
    }

    public Response searchByAliasRaw(String alias, String userSystemId, String userEmail,
                                     String userPassword, int size, int page) {
        return given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .queryParam("size", size)
                .queryParam("page", page)
                .when().get("/objects/search/byAlias/{alias}", alias);
    }

    public List<ObjectBody> searchByAliasPattern(String pattern, String userSystemId, String userEmail,
                                                  String userPassword, int size, int page) {
        return Arrays.asList(
                given()
                        .queryParam("userSystemID", userSystemId)
                        .queryParam("userEmail", userEmail)
                        .queryParam("userPassword", userPassword)
                        .queryParam("size", size)
                        .queryParam("page", page)
                        .when().get("/objects/search/byAliasPattern/{pattern}", pattern)
                        .then().statusCode(200)
                        .extract().as(ObjectBody[].class));
    }

    public Response searchByAliasPatternRaw(String pattern, String userSystemId, String userEmail,
                                            String userPassword, int size, int page) {
        return given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .queryParam("size", size)
                .queryParam("page", page)
                .when().get("/objects/search/byAliasPattern/{pattern}", pattern);
    }

    public List<ObjectBody> searchByType(String type, String userSystemId, String userEmail,
                                         String userPassword, int size, int page) {
        return Arrays.asList(
                given()
                        .queryParam("userSystemID", userSystemId)
                        .queryParam("userEmail", userEmail)
                        .queryParam("userPassword", userPassword)
                        .queryParam("size", size)
                        .queryParam("page", page)
                        .when().get("/objects/search/byType/{type}", type)
                        .then().statusCode(200)
                        .extract().as(ObjectBody[].class));
    }

    public Response searchByTypeRaw(String type, String userSystemId, String userEmail,
                                    String userPassword, int size, int page) {
        return given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .queryParam("size", size)
                .queryParam("page", page)
                .when().get("/objects/search/byType/{type}", type);
    }

    public List<ObjectBody> searchByStatus(String status, String userSystemId, String userEmail,
                                           String userPassword, int size, int page) {
        return Arrays.asList(
                given()
                        .queryParam("userSystemID", userSystemId)
                        .queryParam("userEmail", userEmail)
                        .queryParam("userPassword", userPassword)
                        .queryParam("size", size)
                        .queryParam("page", page)
                        .when().get("/objects/search/byStatus/{status}", status)
                        .then().statusCode(200)
                        .extract().as(ObjectBody[].class));
    }

    public Response searchByStatusRaw(String status, String userSystemId, String userEmail,
                                      String userPassword, int size, int page) {
        return given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .queryParam("size", size)
                .queryParam("page", page)
                .when().get("/objects/search/byStatus/{status}", status);
    }

    public List<ObjectBody> searchByLocation(double lat, double lng, double distance, String units,
                                             String userSystemId, String userEmail, String userPassword,
                                             int size, int page) {
        var req = given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .queryParam("size", size)
                .queryParam("page", page);
        if (units != null) req = req.queryParam("units", units);
        return Arrays.asList(
                req.when().get("/objects/search/byLocation/{lat}/{lng}/{distance}", lat, lng, distance)
                        .then().statusCode(200)
                        .extract().as(ObjectBody[].class));
    }

    public Response searchByLocationRaw(double lat, double lng, double distance, String units,
                                        String userSystemId, String userEmail, String userPassword,
                                        int size, int page) {
        var req = given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .queryParam("size", size)
                .queryParam("page", page);
        if (units != null) req = req.queryParam("units", units);
        return req.when().get("/objects/search/byLocation/{lat}/{lng}/{distance}", lat, lng, distance);
    }

    public Response bindObjectsRaw(String parentSysId, String parentObjId, ObjectChildId child,
                                   String userSystemId, String userEmail, String userPassword) {
        return given()
                .queryParam("userSystemID", userSystemId)
                .queryParam("userEmail", userEmail)
                .queryParam("userPassword", userPassword)
                .body(child)
                .when().put("/objects/{parentSysId}/{parentObjId}/children", parentSysId, parentObjId);
    }
}
