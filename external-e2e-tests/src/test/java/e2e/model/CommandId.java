package e2e.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CommandId {
    private String systemID;
    private String commandId;

    public CommandId() {}

    public CommandId(String systemID, String commandId) {
        this.systemID = systemID;
        this.commandId = commandId;
    }

    public String getSystemID() { return systemID; }
    public void setSystemID(String systemID) { this.systemID = systemID; }

    public String getCommandId() { return commandId; }
    public void setCommandId(String commandId) { this.commandId = commandId; }
}
