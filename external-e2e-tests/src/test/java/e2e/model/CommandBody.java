package e2e.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommandBody {
    // JSON key is "id" (server uses @JsonProperty("id") on the commandId field)
    private CommandId id;
    private String command;
    private TargetObject targetObject;
    private String invocationTimestamp;
    private UserRef invokedBy;
    private Map<String, Object> commandAttributes;

    public CommandBody() {}

    public static CommandBody forInvoke(String command,
                                        String userSystemId, String userEmail,
                                        String objSystemId, String objId,
                                        Map<String, Object> attrs) {
        CommandBody b = new CommandBody();
        b.command = command;
        b.invokedBy = UserRef.of(userSystemId, userEmail);
        b.targetObject = TargetObject.of(objSystemId, objId);
        b.commandAttributes = attrs;
        return b;
    }

    public CommandId getId() { return id; }
    public void setId(CommandId id) { this.id = id; }

    public String getCommand() { return command; }
    public void setCommand(String command) { this.command = command; }

    public TargetObject getTargetObject() { return targetObject; }
    public void setTargetObject(TargetObject targetObject) { this.targetObject = targetObject; }

    public String getInvocationTimestamp() { return invocationTimestamp; }
    public void setInvocationTimestamp(String invocationTimestamp) { this.invocationTimestamp = invocationTimestamp; }

    public UserRef getInvokedBy() { return invokedBy; }
    public void setInvokedBy(UserRef invokedBy) { this.invokedBy = invokedBy; }

    public Map<String, Object> getCommandAttributes() { return commandAttributes; }
    public void setCommandAttributes(Map<String, Object> commandAttributes) { this.commandAttributes = commandAttributes; }
}
