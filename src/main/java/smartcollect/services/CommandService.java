package smartcollect.services;

import java.util.List;

import smartcollect.boundaries.CommandBoundary;

public interface CommandService {
	List<Object> invokeCommand(CommandBoundary command, String userPassword);

    List<CommandBoundary> getAllCommandsHistory(String userSystemID, String userEmail,
                                               String userPassword, int size, int page);

    void deleteAllCommands(String userSystemID, String userEmail, String userPassword);
}
