package smartcollect.services.impl;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartcollect.boundaries.ObjectBoundary;
import smartcollect.converters.ObjectConverter;
import smartcollect.entities.ObjectEntity;
import smartcollect.errors.BadRequestException;
import smartcollect.errors.NotFoundException;
import smartcollect.repositories.ObjectRepository;
import smartcollect.repositories.UserRepository;
import smartcollect.services.ObjectService;




@Service
public class ObjectServiceImpl implements ObjectService {
	private ObjectRepository objectRepository;
	private UserRepository userRepository;
	private ObjectConverter objectConverter;
	private String systemID;
	private Log logger = LogFactory.getLog(ObjectServiceImpl.class);

	public ObjectServiceImpl(
			ObjectRepository objectRepository,
			UserRepository userRepository,
			ObjectConverter objectConverter,
			@Value("${spring.application.name}") String systemID) {
		this.objectRepository = objectRepository;
		this.userRepository = userRepository;
		this.objectConverter = objectConverter;
		this.systemID = systemID;
	}

	@Override
	@Transactional(readOnly = false)
	public ObjectBoundary createObject(ObjectBoundary object) {
		if (object == null) {
			throw new BadRequestException("Object must not be null");
		}
		if (object.getType() == null) {
			throw new BadRequestException("Object type must not be null");
		}
		if (object.getAlias() == null) {
			throw new BadRequestException("Object alias must not be null");
		}
		if (object.getActive() == null) {
			throw new BadRequestException("Object active must not be null");
		}
		if (object.getCreatedBy() == null) {
			throw new BadRequestException("Object createdBy must not be null");
		}

		Map<String, Object> userIdMap = (Map<String, Object>) object.getCreatedBy().get("userId");

		if (userIdMap == null) {
			throw new BadRequestException("Object createdBy userId must not be null");
		}

		// 1. Verify the creating user exists in the database (MongoDB)
		String userSuperapp = (String) userIdMap.get("superapp");
		String userEmail = (String) userIdMap.get("email");
		String userInternalId = userSuperapp + "#" + userEmail; 

		if (!this.userRepository.existsById(userInternalId)) {
			throw new NotFoundException("User with ID " + userInternalId + " does not exist. Cannot create object.");
		}

		// 2. Generate a universally unique identifier (UUID) that persists across server restarts
		String generatedObjectId = UUID.randomUUID().toString();
		String internalId = this.systemID + "#" + generatedObjectId;

		Map<String, Object> objectIdMap = new HashMap<>();
		objectIdMap.put("objectId", generatedObjectId);
		objectIdMap.put("systemID", this.systemID);

		// Update the Boundary with server-generated data
		object.setId(internalId);
		object.setObjectId(objectIdMap);
		object.setCreationTimestamp(ZonedDateTime.now()); // יצירת תאריך אוטומטי בשרת

		if (object.getObjectDetails() == null) {
			object.setObjectDetails(new HashMap<>());
		}

		if (object.getLocation() == null) {
			object.setLocation(new HashMap<>());
		}

		// 3. Strict layer separation (Convert to Entity -> Save -> Convert to Boundary)
		ObjectEntity entity = this.objectConverter.toEntity(object);
		ObjectEntity savedEntity = this.objectRepository.save(entity);

		return this.objectConverter.toBoundary(savedEntity);
	}

	@Override
	@Transactional(readOnly = true)
	public ObjectBoundary getObject(String systemID, String objectId) {
		if (systemID == null) {
			throw new BadRequestException("SystemID must not be null");
		}
		if (objectId == null) {
			throw new BadRequestException("ObjectID must not be null");
		}

		String internalId = systemID + "#" + objectId;

		// The Repository returns an Entity; we extract it and convert it to a Boundary
		Optional<ObjectEntity> entityOptional = this.objectRepository.findById(internalId);

		if (entityOptional.isEmpty()) {
			throw new NotFoundException("Object does not exist");
		}

		return this.objectConverter.toBoundary(entityOptional.get());
	}

	@Override
	@Transactional(readOnly = false)
	public void updateObject(String systemID, String objectId, ObjectBoundary update) {
		if (systemID == null) {
			throw new BadRequestException("SystemID must not be null");
		}
		if (objectId == null) {
			throw new BadRequestException("ObjectID must not be null");
		}
		if (update == null) {
			throw new BadRequestException("Update must not be null");
		}

		String internalId = systemID + "#" + objectId;

		// Retrieve the existing Entity from the DB
		Optional<ObjectEntity> existingEntityOptional = this.objectRepository.findById(internalId);

		if (existingEntityOptional.isEmpty()) {
			throw new NotFoundException("Object does not exist");
		}

		ObjectEntity entity = existingEntityOptional.get();

		// Update restrictions: update only the allowed fields within the Entity
		// Completely ignore attempts to modify: id, objectId, systemID, creationTimestamp, createdBy

		if (update.getType() != null) {
			entity.setType(update.getType());
		}

		if (update.getAlias() != null) {
			entity.setAlias(update.getAlias());
		}

		if (update.getActive() != null) {
			entity.setActive(update.getActive());
		}

		if (update.getLocation() != null) {
			entity.setLocation(update.getLocation());
		}

		if (update.getObjectDetails() != null) {
			entity.setObjectDetails(update.getObjectDetails());
		}

		// Save the updated Entity back to MongoDB
		this.objectRepository.save(entity);
	}

	@Override
	@Transactional(readOnly = true)
	public Iterable<ObjectBoundary> getAllObjects() {
		return this.objectRepository.findAll()
				.stream()
				.map(this.objectConverter::toBoundary)
				.peek(this.logger::trace)
				.toList();		
	}

	@Override
	@Transactional(readOnly = false)
	public void deleteAllObjects() {
		this.objectRepository.deleteAll();
	}
}