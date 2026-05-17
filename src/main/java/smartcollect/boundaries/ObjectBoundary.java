package smartcollect.boundaries;

import java.time.ZonedDateTime;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.keyvalue.annotation.KeySpace;
import com.fasterxml.jackson.annotation.JsonIgnore;

@KeySpace("objects")
public class ObjectBoundary {
	@Id
	private String id; // key for RAM Map storage

	private Map<String, Object> objectId;
	private String type;
	private String alias;
	private Boolean active;
	private ZonedDateTime creationTimestamp;
	private Map<String, Object> location;
	private Map<String, Object> createdBy;
	private Map<String, Object> objectDetails;

	public ObjectBoundary() {
	}
	
	@JsonIgnore
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Map<String, Object> getObjectId() {
		return objectId;
	}

	public void setObjectId(Map<String, Object> objectId) {
		this.objectId = objectId;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(String alias) {
		this.alias = alias;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public ZonedDateTime getCreationTimestamp() {
		return creationTimestamp;
	}

	public void setCreationTimestamp(ZonedDateTime creationTimestamp) {
		this.creationTimestamp = creationTimestamp;
	}

	public Map<String, Object> getLocation() {
		return location;
	}

	public void setLocation(Map<String, Object> location) {
		this.location = location;
	}

	public Map<String, Object> getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(Map<String, Object> createdBy) {
		this.createdBy = createdBy;
	}

	public Map<String, Object> getObjectDetails() {
		return objectDetails;
	}

	public void setObjectDetails(Map<String, Object> objectDetails) {
		this.objectDetails = objectDetails;
	}

	@Override
	public String toString() {
		return "{"
				+ "id:" + id
				+ ", objectId:" + objectId
				+ ", type:" + type
				+ ", alias:" + alias
				+ ", active:" + active
				+ ", creationTimestamp:" + creationTimestamp
				+ ", location:" + location
				+ ", createdBy:" + createdBy
				+ ", objectDetails:" + objectDetails
				+ "}";
	}
}