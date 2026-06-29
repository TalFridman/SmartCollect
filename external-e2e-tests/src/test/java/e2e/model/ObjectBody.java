package e2e.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ObjectBody {
    // JSON key is "id" (server uses @JsonProperty("id") on the objectId field)
    private ObjectId id;
    private String type;
    private String alias;
    private String status;
    private Boolean active;
    private String creationTimestamp;
    private UserRef createdBy;
    private Location location;
    private Map<String, Object> objectDetails;

    public ObjectBody() {}

    public static ObjectBody forCreate(String type, String alias, String status, boolean active,
                                       String operatorSystemId, String operatorEmail) {
        ObjectBody b = new ObjectBody();
        b.type = type;
        b.alias = alias;
        b.status = status;
        b.active = active;
        b.createdBy = UserRef.of(operatorSystemId, operatorEmail);
        return b;
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public String getCreationTimestamp() { return creationTimestamp; }
    public void setCreationTimestamp(String creationTimestamp) { this.creationTimestamp = creationTimestamp; }

    public UserRef getCreatedBy() { return createdBy; }
    public void setCreatedBy(UserRef createdBy) { this.createdBy = createdBy; }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }

    public Map<String, Object> getObjectDetails() { return objectDetails; }
    public void setObjectDetails(Map<String, Object> objectDetails) { this.objectDetails = objectDetails; }
}
