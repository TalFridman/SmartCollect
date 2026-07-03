package e2e.users;

import e2e.BaseTest;
import e2e.model.UserRequest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static e2e.TestConstants.DEFAULT_PASSWORD;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fills the null/whitespace-variant gaps left by UserValidationTests (which already covers
 * the blank/empty-string cases for most fields).
 */
public class UserValidationExtraTests extends BaseTest {

    @Test
    void testCreate_whitespaceEmail_returns400() {
        Response r = userApi.createUserRaw(new UserRequest("   ", DEFAULT_PASSWORD, "END_USER", "U", "a.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_nullUsername_returns400() {
        Response r = userApi.createUserRaw(new UserRequest("nulluser@e2e.test", DEFAULT_PASSWORD, "END_USER", null, "a.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_whitespaceUsername_returns400() {
        Response r = userApi.createUserRaw(new UserRequest("wsuser@e2e.test", DEFAULT_PASSWORD, "END_USER", "   ", "a.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_nullAvatar_returns400() {
        Response r = userApi.createUserRaw(new UserRequest("nullavatar@e2e.test", DEFAULT_PASSWORD, "END_USER", "U", null));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_whitespaceAvatar_returns400() {
        Response r = userApi.createUserRaw(new UserRequest("wsavatar@e2e.test", DEFAULT_PASSWORD, "END_USER", "U", "   "));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_whitespaceRole_returns400() {
        Response r = userApi.createUserRaw(new UserRequest("wsrole@e2e.test", DEFAULT_PASSWORD, "   ", "U", "a.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_nullPassword_returns400() {
        Response r = userApi.createUserRaw(new UserRequest("nullpw@e2e.test", null, "END_USER", "U", "a.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_whitespacePassword_returns400() {
        Response r = userApi.createUserRaw(new UserRequest("wspw@e2e.test", "     ", "END_USER", "U", "a.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_malformedEmail_missingAtSign_returns400() {
        Response r = userApi.createUserRaw(new UserRequest("not-an-email", DEFAULT_PASSWORD, "END_USER", "U", "a.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_malformedEmail_missingDomain_returns400() {
        Response r = userApi.createUserRaw(new UserRequest("user@", DEFAULT_PASSWORD, "END_USER", "U", "a.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_passwordExactlyFiveCharsWithDigitAndSpecial_succeeds() {
        Response r = userApi.createUserRaw(new UserRequest("minpw@e2e.test", "a1!bc", "END_USER", "U", "a.png"));
        assertThat(r.statusCode()).isEqualTo(200);
    }

    @Test
    void testCreate_passwordFourChars_tooShort_returns400() {
        Response r = userApi.createUserRaw(new UserRequest("fourchar@e2e.test", "a1!b", "END_USER", "U", "a.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }
}
