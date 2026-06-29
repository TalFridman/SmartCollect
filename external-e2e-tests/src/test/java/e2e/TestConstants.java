package e2e;

public final class TestConstants {

    public static final String BASE_URL =
            System.getProperty("base.url", "http://localhost:8084");
    public static final String BASE_PATH = "/ambient-invisible-intelligence";

    public static final String API_VERSION_HEADER = "API-Version";
    public static final String API_VERSION        = "1.4";

    public static final String SYSTEM_ID = "2026b.tal.fridman";

    public static final String ADMIN_EMAIL    = "admin@e2e.test";
    public static final String ADMIN_PASSWORD = "Admin1!e2e";
    public static final String ADMIN_USERNAME = "E2E Admin";
    public static final String ADMIN_AVATAR   = "admin.png";
    public static final String ADMIN_ROLE     = "ADMIN";

    public static final String OPERATOR_EMAIL    = "operator@e2e.test";
    public static final String OPERATOR_PASSWORD = "Oper8!e2e";
    public static final String OPERATOR_USERNAME = "E2E Operator";
    public static final String OPERATOR_AVATAR   = "operator.png";
    public static final String OPERATOR_ROLE     = "OPERATOR";

    public static final String ENDUSER_EMAIL    = "enduser@e2e.test";
    public static final String ENDUSER_PASSWORD = "User1!e2e";
    public static final String ENDUSER_USERNAME = "E2E EndUser";
    public static final String ENDUSER_AVATAR   = "user.png";
    public static final String ENDUSER_ROLE     = "END_USER";

    public static final String DEFAULT_PASSWORD = "Passw0rd!";

    private TestConstants() {}
}
