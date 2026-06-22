package smartcollect.entities;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

//1. Annotation directing MongoDB on which collection to use for saving data
@Document(collection = "objects")
public class ObjectEntity {

	// 2. Mandatory annotation - marks the primary key in the database
	@Id
	private String id;

	// 3. Define the actual class fields
	private String type;
	private String alias;
	private String status;
	private Boolean active;
	private Map<String, Object> location;
	private Map<String, Object> moreAttributes;
	private Map<String, Object> objectId;
	private Map<String, Object> createdBy;
	private Date creationTimestamp;
	private List<String> children = new ArrayList<>();

	// --- Getters & Setters ---
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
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

	public Map<String, Object> getLocation() {
		return location;
	}

	public void setLocation(Map<String, Object> location) {
		this.location = location;
	}

	public Map<String, Object> getMoreAttributes() {
		return moreAttributes;
	}

	public void setMoreAttributes(Map<String, Object> moreAttributes) {
		this.moreAttributes = moreAttributes;
	}

	public Map<String, Object> getObjectId() {
		return objectId;
	}

	public void setObjectId(Map<String, Object> objectId) {
		this.objectId = objectId;
	}

	public Map<String, Object> getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(Map<String, Object> createdBy) {
		this.createdBy = createdBy;
	}

	public Date getCreationTimestamp() {
		return creationTimestamp;
	}

	public void setCreationTimestamp(Date creationTimestamp) {
		this.creationTimestamp = creationTimestamp;
	}

	public List<String> getChildren() {
		return children;
	}

	public void setChildren(List<String> children) {
		this.children = children;
	}
}
