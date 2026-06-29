package e2e.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserRef {
    private UserId userId;

    public UserRef() {}

    public UserRef(UserId userId) {
        this.userId = userId;
    }

    public static UserRef of(String systemID, String email) {
        return new UserRef(new UserId(systemID, email));
    }

    public UserId getUserId() { return userId; }
    public void setUserId(UserId userId) { this.userId = userId; }
}
