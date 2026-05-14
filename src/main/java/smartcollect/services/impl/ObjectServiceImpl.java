package smartcollect.services.impl;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import smartcollect.boundaries.ObjectBoundary;
import smartcollect.repositories.ObjectRepository;
import smartcollect.services.ObjectService;

@Service
public class ObjectServiceImpl implements ObjectService {
	private ObjectRepository objectRepository;
	private String systemID;
	private AtomicLong objectCounter;

	public ObjectServiceImpl(
			ObjectRepository objectRepository,
			@Value("${spring.application.name}") String systemID) {
		this.objectRepository = objectRepository;
		this.systemID = systemID;
		this.objectCounter = new AtomicLong(1);
	}

	@Override
	public ObjectBoundary createObject(ObjectBoundary object) {
		if (object == null) {
			throw new RuntimeException("Object must not be null");
		}

		if (object.getType() == null) {
			throw new RuntimeException("Object type must not be null");
		}

		if (object.getAlias() == null) {
			throw new RuntimeException("Object alias must not be null");
		}

		if (object.getActive() == null) {
			throw new RuntimeException("Object active must not be null");
		}

		if (object.getCreatedBy() == null) {
			throw new RuntimeException("Object createdBy must not be null");
		}

		String generatedObjectId = "" + this.objectCounter.getAndIncrement();
		String internalId = this.systemID + "#" + generatedObjectId;

		Map<String, Object> objectId = new HashMap<>();
		objectId.put("objectId", generatedObjectId);
		objectId.put("systemID", this.systemID);

		object.setId(internalId);
		object.setObjectId(objectId);
		object.setCreationTimestamp(ZonedDateTime.now());

		if (object.getObjectDetails() == null) {
			object.setObjectDetails(new HashMap<>());
		}

		if (object.getLocation() == null) {
			object.setLocation(new HashMap<>());
		}

		this.objectRepository.save(object);

		return object;
	}

	@Override
	public ObjectBoundary getObject(String systemID, String objectId) {
		if (systemID == null) {
			throw new RuntimeException("SystemID must not be null");
		}

		if (objectId == null) {
			throw new RuntimeException("ObjectID must not be null");
		}

		String internalId = systemID + "#" + objectId;

		Optional<ObjectBoundary> object = this.objectRepository.findById(internalId);

		if (object.isEmpty()) {
			throw new RuntimeException("Object does not exist");
		}

		return object.get();
	}

	@Override
	public void updateObject(String systemID, String objectId, ObjectBoundary update) {
		if (systemID == null) {
			throw new RuntimeException("SystemID must not be null");
		}

		if (objectId == null) {
			throw new RuntimeException("ObjectID must not be null");
		}

		if (update == null) {
			throw new RuntimeException("Update must not be null");
		}

		String internalId = systemID + "#" + objectId;

		Optional<ObjectBoundary> existingObject = this.objectRepository.findById(internalId);

		if (existingObject.isEmpty()) {
			throw new RuntimeException("Object does not exist");
		}

		ObjectBoundary object = existingObject.get();

		// PUT must not change:
		// id, objectId, creationTimestamp, createdBy

		if (update.getType() != null) {
			object.setType(update.getType());
		}

		if (update.getAlias() != null) {
			object.setAlias(update.getAlias());
		}

		if (update.getActive() != null) {
			object.setActive(update.getActive());
		}

		if (update.getLocation() != null) {
			object.setLocation(update.getLocation());
		}

		if (update.getObjectDetails() != null) {
			object.setObjectDetails(update.getObjectDetails());
		}

		this.objectRepository.save(object);
	}

	@Override
	public Iterable<ObjectBoundary> getAllObjects() {
		return this.objectRepository.findAll();
	}

	@Override
	public void deleteAllObjects() {
		this.objectRepository.deleteAll();
	}
}