package e2e.users;

import e2e.BaseTest;
import e2e.model.UserRequest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class UserValidationTests extends BaseTest {

    @Test
    void testCreate_nullEmail_returns400() {
        Response r = userApi.createUserRaw(
                new UserRequest(null, DEFAULT_PASSWORD, "END_USER", "User", "u.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_blankEmail_returns400() {
        Response r = userApi.createUserRaw(
                new UserRequest("   ", DEFAULT_PASSWORD, "END_USER", "User", "u.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_passwordTooShort_returns400() {
        Response r = userApi.createUserRaw(
                new UserRequest("short@test.com", "A1!", "END_USER", "User", "u.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_passwordNoDigit_returns400() {
        Response r = userApi.createUserRaw(
                new UserRequest("nodigit@test.com", "NoDigit!", "END_USER", "User", "u.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_passwordNoSpecialChar_returns400() {
        Response r = userApi.createUserRaw(
                new UserRequest("nospecial@test.com", "NoSpecial1", "END_USER", "User", "u.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_nullRole_returns400() {
        Response r = userApi.createUserRaw(
                new UserRequest("norole@test.com", DEFAULT_PASSWORD, null, "User", "u.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_blankUsername_returns400() {
        Response r = userApi.createUserRaw(
                new UserRequest("blanku@test.com", DEFAULT_PASSWORD, "END_USER", "  ", "u.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_blankAvatar_returns400() {
        Response r = userApi.createUserRaw(
                new UserRequest("blanka@test.com", DEFAULT_PASSWORD, "END_USER", "User", "  "));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testCreate_duplicateEmail_returns400() {
        userApi.createUser(
                new UserRequest("dup@test.com", DEFAULT_PASSWORD, "END_USER", "Dup", "dup.png"));

        Response r = userApi.createUserRaw(
                new UserRequest("dup@test.com", DEFAULT_PASSWORD, "END_USER", "Dup2", "dup2.png"));
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testLogin_wrongPassword_returns401() {
        userApi.createUser(
                new UserRequest("wrong@test.com", DEFAULT_PASSWORD, "END_USER", "Wrong", "w.png"));

        Response r = userApi.loginRaw(SYSTEM_ID, "wrong@test.com", "BadPassword9!");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testLogin_nonExistentUser_returns401() {
        Response r = userApi.loginRaw(SYSTEM_ID, "nobody@doesnotexist.com", DEFAULT_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testUpdate_wrongPassword_returns401() {
        userApi.createUser(
                new UserRequest("updatewrong@test.com", DEFAULT_PASSWORD, "END_USER", "UW", "uw.png"));

        Response r = userApi.updateUserRaw(SYSTEM_ID, "updatewrong@test.com", "WrongPass9!",
                new UserRequest(null, null, null, "Updated", null));
        assertThat(r.statusCode()).isEqualTo(401);
    }
}
