package smartcollect.services.impl;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import smartcollect.boundaries.CommandBoundary;
import smartcollect.converters.CommandConverter;
import smartcollect.entities.CommandEntity;
import smartcollect.errors.BadRequestException;
import smartcollect.repositories.CommandRepository;
import smartcollect.services.CommandService;

@Service
public class CommandServiceImpl implements CommandService {
	private CommandRepository commandRepository;
	private CommandConverter commandConverter;
	private String systemID;
	private AtomicLong commandCounter;

	public CommandServiceImpl(
			CommandRepository commandRepository,
			CommandConverter commandConverter,
			@Value("${spring.application.name}") String systemID) {
		this.commandRepository = commandRepository;
		this.commandConverter = commandConverter;
		this.systemID = systemID;
		this.commandCounter = new AtomicLong(1);
	}

	@Override
	public Object[] invokeCommand(CommandBoundary command) {
		if (command == null) {
			throw new BadRequestException("Command must not be null");
		}

		if (command.getCommand() == null) {
			throw new BadRequestException("Command name must not be null");
		}

		String generatedCommandId = "" + this.commandCounter.getAndIncrement();

		Map<String, Object> id = new HashMap<>();
		id.put("commandId", generatedCommandId);
		id.put("systemID", this.systemID);

		command.setCommandId(id);

		String internalId = this.systemID + "#" + generatedCommandId;
		command.setInternalId(internalId);

		command.setCreationTimestamp(ZonedDateTime.now());

		CommandEntity entity = this.commandConverter.toEntity(command);
		this.commandRepository.save(entity);

		return new Object[] { command };
	}

	@Override
	public Iterable<CommandBoundary> getAllCommands() {
		return StreamSupport
				.stream(this.commandRepository.findAll().spliterator(), false)
				.map(this.commandConverter::toBoundary)
				.toList();
	}

	@Override
	public void deleteAllCommands() {
		this.commandRepository.deleteAll();
	}
}
