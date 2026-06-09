package smartcollect.services;

import java.util.List;

import smartcollect.boundaries.CommandBoundary;

public interface CommandService {
	List<Object> invokeCommand(CommandBoundary command);
	List<CommandBoundary> getAllCommandsHistory();
	void deleteAllCommands();
}
