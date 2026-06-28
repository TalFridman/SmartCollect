package ambient_invisible_intelligence.logic;

import java.util.List;
import java.util.Optional;

import ambient_invisible_intelligence.boundaries.ObjectBoundary;

public interface ObjectsService {
	ObjectBoundary createObject(ObjectBoundary object, String userPassword);

    void updateObject(String systemID, String objectId, ObjectBoundary update,
                      String userSystemID, String userEmail, String userPassword);

    Optional<ObjectBoundary> getSpecificObject(String systemID, String objectId,
                                               String userSystemID, String userEmail, String userPassword);

    List<ObjectBoundary> getAllObjects(String userSystemID, String userEmail, String userPassword,
                                      int size, int page);

    void deleteAllObjects(String userSystemID, String userEmail, String userPassword);

    void bindObjects(String parentSystemID, String parentObjectId,
                     String childSystemID, String childObjectId,
                     String userSystemID, String userEmail, String userPassword);

    List<ObjectBoundary> getChildren(String parentSystemID, String parentObjectId,
                                     String userSystemID, String userEmail, String userPassword,
                                     int size, int page);

    List<ObjectBoundary> getParents(String childSystemID, String childObjectId,
                                    String userSystemID, String userEmail, String userPassword,
                                    int size, int page);

    List<ObjectBoundary> searchByAlias(String alias,
                                       String userSystemID, String userEmail, String userPassword,
                                       int size, int page);

    List<ObjectBoundary> searchByAliasPattern(String pattern,
                                              String userSystemID, String userEmail, String userPassword,
                                              int size, int page);

    List<ObjectBoundary> searchByType(String type,
                                      String userSystemID, String userEmail, String userPassword,
                                      int size, int page);

    List<ObjectBoundary> searchByStatus(String status,
                                        String userSystemID, String userEmail, String userPassword,
                                        int size, int page);

    List<ObjectBoundary> searchByLocation(double lat, double lng, double distance, String units,
                                          String userSystemID, String userEmail, String userPassword,
                                          int size, int page);
}
