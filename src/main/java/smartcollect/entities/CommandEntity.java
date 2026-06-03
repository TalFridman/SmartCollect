package smartcollect.entities;

import java.util.Date;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "commands")
public class CommandEntity {

	@Id
	private String id;

	private Map<String, Object> commandId;
	private String command;
	private Map<String, Object> targetObject;
	private Date creationTimestamp;
	private Map<String, Object> invokedBy;
	private Map<String, Object> commandAttributes;

	public CommandEntity() {
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Map<String, Object> getCommandId() {
		return commandId;
	}

	public void setCommandId(Map<String, Object> commandId) {
		this.commandId = commandId;
	}

	public String getCommand() {
		return command;
	}

	public void setCommand(String command) {
		this.command = command;
	}

	public Map<String, Object> getTargetObject() {
		return targetObject;
	}

	public void setTargetObject(Map<String, Object> targetObject) {
		this.targetObject = targetObject;
	}

	public Date getCreationTimestamp() {
		return creationTimestamp;
	}

	public void setCreationTimestamp(Date creationTimestamp) {
		this.creationTimestamp = creationTimestamp;
	}

	public Map<String, Object> getInvokedBy() {
		return invokedBy;
	}

	public void setInvokedBy(Map<String, Object> invokedBy) {
		this.invokedBy = invokedBy;
	}

	public Map<String, Object> getCommandAttributes() {
		return commandAttributes;
	}

	public void setCommandAttributes(Map<String, Object> commandAttributes) {
		this.commandAttributes = commandAttributes;
	}
}
