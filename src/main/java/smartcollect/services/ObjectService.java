package smartcollect.services;

import java.util.List;
import java.util.Optional;

import smartcollect.boundaries.ObjectBoundary;

public interface ObjectService {
	ObjectBoundary createObject(ObjectBoundary object);
	void updateObject(String systemID, String objectId, ObjectBoundary update);
	Optional<ObjectBoundary> getSpecificObject(String systemID, String objectId);
	List<ObjectBoundary> getAllObjects();
	void deleteAllObjects();
	void bindObjects(String parentSystemID, String parentObjectId, String childSystemID, String childObjectId);
	List<ObjectBoundary> getChildren(String parentSystemID, String parentObjectId);
	List<ObjectBoundary> getParents(String childSystemID, String childObjectId);
}
