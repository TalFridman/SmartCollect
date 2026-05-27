package smartcollect.services.impl;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import smartcollect.boundaries.CommandBoundary;
import smartcollect.errors.BadRequestException;
import smartcollect.repositories.CommandRepository;
import smartcollect.services.CommandService;

@Service
public class CommandServiceImpl implements CommandService {
	private CommandRepository commandRepository;
	private String systemID;
	private AtomicLong commandCounter;

	public CommandServiceImpl(
			CommandRepository commandRepository,
			@Value("${spring.application.name}") String systemID) {
		this.commandRepository = commandRepository;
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

		command.setId(id);

		String internalId = this.systemID + "#" + generatedCommandId;
		command.setInternalId(internalId);

		command.setInvocationTimestamp(ZonedDateTime.now());

		this.commandRepository.save(command);

		return new Object[] { command };
	}

	@Override
	public Iterable<CommandBoundary> getAllCommands() {
		return this.commandRepository.findAll();
	}

	@Override
	public void deleteAllCommands() {
		this.commandRepository.deleteAll();
	}
}