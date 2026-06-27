package ambient_invisible_intelligence.logic;

import java.util.List;

import ambient_invisible_intelligence.boundaries.CommandBoundary;

public interface CommandsService {
	List<Object> invokeCommand(CommandBoundary command, String userPassword);

    List<CommandBoundary> getAllCommandsHistory(String userSystemID, String userEmail,
                                               String userPassword, int size, int page);

    void deleteAllCommands(String userSystemID, String userEmail, String userPassword);
}
