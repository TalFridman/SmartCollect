package ambient_invisible_intelligence.data;

import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "object_relations")
public class ObjectRelationEntity {

	@Id
	private String id;

	@ManyToOne
	@JoinColumn(name = "parentObject")
	private ObjectEntity parentObject;

	@ManyToOne
	@JoinColumn(name = "childObject")
	private ObjectEntity childObject;

	private Date creationTimestamp;

	public ObjectRelationEntity() {
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public ObjectEntity getParentObject() {
		return parentObject;
	}

	public void setParentObject(ObjectEntity parentObject) {
		this.parentObject = parentObject;
	}

	public ObjectEntity getChildObject() {
		return childObject;
	}

	public void setChildObject(ObjectEntity childObject) {
		this.childObject = childObject;
	}

	public Date getCreationTimestamp() {
		return creationTimestamp;
	}

	public void setCreationTimestamp(Date creationTimestamp) {
		this.creationTimestamp = creationTimestamp;
	}
}
