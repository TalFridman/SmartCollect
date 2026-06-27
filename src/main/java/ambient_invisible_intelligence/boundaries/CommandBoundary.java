package ambient_invisible_intelligence.boundaries;

import java.time.ZonedDateTime;
import java.util.Map;

import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class CommandBoundary {
	@Id
	private String internalId; // internal composite key, not exposed in JSON

	private Map<String, Object> commandId;
	private String command;
	private Map<String, Object> targetObject;
	private ZonedDateTime creationTimestamp;
	private Map<String, Object> invokedBy;
	private Map<String, Object> commandAttributes;

	public CommandBoundary() {
	}

	@JsonIgnore
	public String getInternalId() {
		return internalId;
	}

	public void setInternalId(String internalId) {
		this.internalId = internalId;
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

	public ZonedDateTime getCreationTimestamp() {
		return creationTimestamp;
	}

	public void setCreationTimestamp(ZonedDateTime creationTimestamp) {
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

	@Override
	public String toString() {
		return "{"
				+ "commandId:" + commandId
				+ ", command:" + command
				+ ", targetObject:" + targetObject
				+ ", creationTimestamp:" + creationTimestamp
				+ ", invokedBy:" + invokedBy
				+ ", commandAttributes:" + commandAttributes
				+ "}";
	}
}
