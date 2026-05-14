package smartcollect.services;

import smartcollect.boundaries.ObjectBoundary;

public interface ObjectService {
	ObjectBoundary createObject(ObjectBoundary object);
	ObjectBoundary getObject(String systemID, String objectId);
	void updateObject(String systemID, String objectId, ObjectBoundary update);
	Iterable<ObjectBoundary> getAllObjects();
	void deleteAllObjects();
}