package e2e.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TargetObject {
    private ObjectId id;

    public TargetObject() {}

    public TargetObject(ObjectId id) {
        this.id = id;
    }

    public static TargetObject of(String systemID, String objectId) {
        return new TargetObject(new ObjectId(systemID, objectId));
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }
}
