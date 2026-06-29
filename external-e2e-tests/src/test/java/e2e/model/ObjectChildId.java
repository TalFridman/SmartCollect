package e2e.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ObjectChildId {
    private ObjectId childId;

    public ObjectChildId() {}

    public ObjectChildId(ObjectId childId) {
        this.childId = childId;
    }

    public static ObjectChildId of(String systemID, String objectId) {
        return new ObjectChildId(new ObjectId(systemID, objectId));
    }

    public ObjectId getChildId() { return childId; }
    public void setChildId(ObjectId childId) { this.childId = childId; }
}
