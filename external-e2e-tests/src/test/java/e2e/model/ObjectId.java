package e2e.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ObjectId {
    private String systemID;
    private String objectId;

    public ObjectId() {}

    public ObjectId(String systemID, String objectId) {
        this.systemID = systemID;
        this.objectId = objectId;
    }

    public String getSystemID() { return systemID; }
    public void setSystemID(String systemID) { this.systemID = systemID; }

    public String getObjectId() { return objectId; }
    public void setObjectId(String objectId) { this.objectId = objectId; }
}
