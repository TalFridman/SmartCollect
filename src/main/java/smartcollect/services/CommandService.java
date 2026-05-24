package smartcollect.services;

import smartcollect.boundaries.CommandBoundary;

public interface CommandService {
	Object[] invokeCommand(CommandBoundary command);
	Iterable<CommandBoundary> getAllCommands();
	void deleteAllCommands();
}
