package ambient_invisible_intelligence.logic.impl;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import ambient_invisible_intelligence.boundaries.UserIdBoundary;
import ambient_invisible_intelligence.boundaries.ObjectIdBoundary;
import ambient_invisible_intelligence.boundaries.CommandIdBoundary;
import ambient_invisible_intelligence.boundaries.CommandBoundary;
import ambient_invisible_intelligence.converters.CommandConverter;
import ambient_invisible_intelligence.data.CommandEntity;
import ambient_invisible_intelligence.data.ObjectEntity;
import ambient_invisible_intelligence.data.UserEntity;
import ambient_invisible_intelligence.errors.BadRequestException;
import ambient_invisible_intelligence.errors.GoneException;
import ambient_invisible_intelligence.errors.NotFoundException;
import ambient_invisible_intelligence.logic.AuthService;
import ambient_invisible_intelligence.logic.CommandsService;
import ambient_invisible_intelligence.repositories.CommandRepository;
import ambient_invisible_intelligence.repositories.ObjectRepository;

@Service
public class CommandServiceImpl implements CommandsService {
	private CommandRepository commandRepository;
	private CommandConverter commandConverter;
	private ObjectRepository objectRepository;
	private AuthService authService;
	private String systemID;
	private AtomicLong commandCounter;

	public CommandServiceImpl(
			CommandRepository commandRepository,
			CommandConverter commandConverter,
			ObjectRepository objectRepository,
			AuthService authService,
			@Value("${spring.application.name}") String systemID) {
		this.commandRepository = commandRepository;
		this.commandConverter = commandConverter;
		this.objectRepository = objectRepository;
		this.authService = authService;
		this.systemID = systemID;
		this.commandCounter = new AtomicLong(1);
	}

	@Override
	public List<Object> invokeCommand(CommandBoundary command, String userPassword) {
		if (command == null) {
			throw new BadRequestException("Command must not be null");
		}

		validateNotBlank(command.getCommand(), "Command name");

		// Validate invokedBy structure
		if (command.getInvokedBy() == null) {
			throw new BadRequestException("invokedBy must not be null");
		}

		UserIdBoundary userIdObj = command.getInvokedBy().getUserId();
		if (userIdObj == null) {
			throw new BadRequestException("invokedBy.userId must not be null");
		}

		// Validate targetObject structure
		if (command.getTargetObject() == null) {
			throw new BadRequestException("targetObject must not be null");
		}

		ObjectIdBoundary targetObjId = command.getTargetObject().getObjectId();
		if (targetObjId == null) {
			throw new BadRequestException("targetObject.objectId must not be null");
		}

		// Only END_USER may invoke commands (ADMIN and OPERATOR are blocked)
		String userSystemID = userIdObj.getSystemID();
		String userEmail = userIdObj.getEmail();

		UserEntity userEntity = this.authService.requireEndUser(userSystemID, userEmail, userPassword);

		// Build object internal ID and fetch entity
		String objectSystemID = targetObjId.getSystemID();
		String objectId = targetObjId.getObjectId();
		String objectInternalId = objectSystemID + "#" + objectId;

		ObjectEntity objectEntity = this.objectRepository.findById(objectInternalId)
				.orElseThrow(() -> new NotFoundException("Object " + objectInternalId + " does not exist"));

		// END_USER may only invoke commands on active objects
		if (!Boolean.TRUE.equals(objectEntity.getActive())) {
			throw new NotFoundException("Object not found");
		}

		// Generate command ID and save
		String generatedCommandId = "" + this.commandCounter.getAndIncrement();

		CommandIdBoundary cmdId = new CommandIdBoundary();
		cmdId.setCommandId(generatedCommandId);
		cmdId.setSystemID(this.systemID);

		command.setCommandId(cmdId);

		String internalId = this.systemID + "#" + generatedCommandId;
		command.setInternalId(internalId);

		command.setInvocationTimestamp(ZonedDateTime.now());

		CommandEntity entity = this.commandConverter.toEntity(command);
		entity.setInvokedBy(userEntity);
		entity.setTargetObject(objectEntity);
		this.commandRepository.save(entity);

		return List.of(command);
	}

	@Override
	@Deprecated
	public List<CommandBoundary> getAllCommandsHistory(String userSystemID, String userEmail, String userPassword) {
		throw new GoneException("Version not supported. Please update to 1.4");
	}

	@Override
	public List<CommandBoundary> getAllCommandsHistory(String userSystemID, String userEmail,
	        String userPassword, int size, int page) {
		this.authService.requireAdmin(userSystemID, userEmail, userPassword);

		return this.commandRepository.findAllBy(PageRequest.of(page, size))
				.stream()
				.map(this.commandConverter::toBoundary)
				.toList();
	}

	@Override
	public void deleteAllCommands(String userSystemID, String userEmail, String userPassword) {
		this.authService.requireAdmin(userSystemID, userEmail, userPassword);
		this.commandRepository.deleteAll();
	}
	
	
	private void validateNotBlank(String value, String fieldName) {
		if (value == null || value.trim().isEmpty()) {
			throw new BadRequestException(fieldName + " must not be null or empty");
		}
	}
}
