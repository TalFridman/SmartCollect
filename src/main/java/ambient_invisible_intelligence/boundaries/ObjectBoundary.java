package ambient_invisible_intelligence.boundaries;

import java.time.ZonedDateTime;
import java.util.Map;

import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class ObjectBoundary {
	@Id
	private String id; // internal composite key, not exposed in JSON

	private Map<String, Object> objectId;
	private String type;
	private String alias;
	private String status;
	private Boolean active;
	private ZonedDateTime createdTimestamp;
	private Map<String, Object> location;
	private Map<String, Object> createdBy;
	private Map<String, Object> moreAttributes;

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
	
	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public ZonedDateTime getCreatedTimestamp() {
		return createdTimestamp;
	}

	public void setCreatedTimestamp(ZonedDateTime createdTimestamp) {
		this.createdTimestamp = createdTimestamp;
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

	public Map<String, Object> getMoreAttributes() {
		return moreAttributes;
	}

	public void setMoreAttributes(Map<String, Object> moreAttributes) {
		this.moreAttributes = moreAttributes;
	}

	@Override
	public String toString() {
		return "{"
				+ "id:" + id
				+ ", objectId:" + objectId
				+ ", type:" + type
				+ ", alias:" + alias
				+ ", status:" + status
				+ ", active:" + active
				+ ", createdTimestamp:" + createdTimestamp
				+ ", location:" + location
				+ ", createdBy:" + createdBy
				+ ", moreAttributes:" + moreAttributes
				+ "}";
	}
}
