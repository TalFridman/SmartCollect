package ambient_invisible_intelligence.boundaries;

public class InvokeByIdBoundary {
    private UserIdBoundary userId;

    public InvokeByIdBoundary() {}

    public UserIdBoundary getUserId() { return userId; }
    public void setUserId(UserIdBoundary userId) { this.userId = userId; }
}
