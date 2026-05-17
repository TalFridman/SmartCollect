package smartcollect.boundaries;

import java.time.ZonedDateTime;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.keyvalue.annotation.KeySpace;

import com.fasterxml.jackson.annotation.JsonIgnore;

@KeySpace("commands")
public class CommandBoundary {
	@Id
	private String internalId; // key for RAM Map storage

	private Map<String, Object> id;
	private String command;
	private Map<String, Object> targetObject;
	private ZonedDateTime invocationTimestamp;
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

	public Map<String, Object> getId() {
		return id;
	}

	public void setId(Map<String, Object> id) {
		this.id = id;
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

	public ZonedDateTime getInvocationTimestamp() {
		return invocationTimestamp;
	}

	public void setInvocationTimestamp(ZonedDateTime invocationTimestamp) {
		this.invocationTimestamp = invocationTimestamp;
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
				+ "id:" + id
				+ ", command:" + command
				+ ", targetObject:" + targetObject
				+ ", invocationTimestamp:" + invocationTimestamp
				+ ", invokedBy:" + invokedBy
				+ ", commandAttributes:" + commandAttributes
				+ "}";
	}
}