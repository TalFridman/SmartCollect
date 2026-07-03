package e2e.users;

import e2e.BaseTest;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class UserRoleAndUpdateTests extends BaseTest {

    private UserResponse createEndUser(String email) {
        return userApi.createUser(new UserRequest(email, ENDUSER_PASSWORD, ENDUSER_ROLE, "RoleTestUser", "avatar.png"));
    }

    @Test
    void testCreateUser_invalidRoleString_returns400() {
        UserRequest req = new UserRequest("badrole@e2e.test", DEFAULT_PASSWORD, "admin", "BadRole", "a.png");
        Response r = userApi.createUserRaw(req);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testUpdate_invalidRoleString_returns400() {
        UserResponse user = createEndUser("update-badrole@e2e.test");
        UserRequest update = new UserRequest(null, null, "SUPER_ADMIN", null, null);
        Response r = userApi.updateUserRaw(user.getUserId().getSystemID(), "update-badrole@e2e.test",
                ENDUSER_PASSWORD, update);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testUpdate_blankUsername_returns400() {
        UserResponse user = createEndUser("update-blankuser@e2e.test");
        UserRequest update = new UserRequest(null, null, null, "   ", null);
        Response r = userApi.updateUserRaw(user.getUserId().getSystemID(), "update-blankuser@e2e.test",
                ENDUSER_PASSWORD, update);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testUpdate_blankAvatar_returns400() {
        UserResponse user = createEndUser("update-blankavatar@e2e.test");
        UserRequest update = new UserRequest(null, null, null, null, "");
        Response r = userApi.updateUserRaw(user.getUserId().getSystemID(), "update-blankavatar@e2e.test",
                ENDUSER_PASSWORD, update);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testUpdate_partialUpdate_onlyUsername_roleAndAvatarUnchanged() {
        UserResponse user = createEndUser("update-partial@e2e.test");
        UserRequest update = new UserRequest(null, null, null, "NewUsernameOnly", null);
        userApi.updateUser(user.getUserId().getSystemID(), "update-partial@e2e.test", ENDUSER_PASSWORD, update);

        UserResponse after = userApi.login(user.getUserId().getSystemID(), "update-partial@e2e.test", ENDUSER_PASSWORD);
        assertThat(after.getUsername()).isEqualTo("NewUsernameOnly");
        assertThat(after.getRole()).isEqualTo(ENDUSER_ROLE);
        assertThat(after.getAvatar()).isEqualTo("avatar.png");
    }

    @Test
    void testUpdate_newPasswordTooShort_returns400() {
        UserResponse user = createEndUser("update-shortpw@e2e.test");
        UserRequest update = new UserRequest(null, "a1!", null, null, null);
        Response r = userApi.updateUserRaw(user.getUserId().getSystemID(), "update-shortpw@e2e.test",
                ENDUSER_PASSWORD, update);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testUpdate_newPasswordNoDigit_returns400() {
        UserResponse user = createEndUser("update-nodigit@e2e.test");
        UserRequest update = new UserRequest(null, "NoDigits!", null, null, null);
        Response r = userApi.updateUserRaw(user.getUserId().getSystemID(), "update-nodigit@e2e.test",
                ENDUSER_PASSWORD, update);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testUpdate_newPasswordNoSpecialChar_returns400() {
        UserResponse user = createEndUser("update-nospecial@e2e.test");
        UserRequest update = new UserRequest(null, "NoSpecial1", null, null, null);
        Response r = userApi.updateUserRaw(user.getUserId().getSystemID(), "update-nospecial@e2e.test",
                ENDUSER_PASSWORD, update);
        assertThat(r.statusCode()).isEqualTo(400);
    }

    @Test
    void testUpdate_newPasswordChange_allowsLoginWithNewPassword() {
        UserResponse user = createEndUser("update-newpw@e2e.test");
        UserRequest update = new UserRequest(null, "NewPass9!", null, null, null);
        userApi.updateUser(user.getUserId().getSystemID(), "update-newpw@e2e.test", ENDUSER_PASSWORD, update);

        UserResponse loggedIn = userApi.login(user.getUserId().getSystemID(), "update-newpw@e2e.test", "NewPass9!");
        assertThat(loggedIn).isNotNull();
    }

    @Test
    void testUpdate_newPasswordChange_oldPasswordNoLongerWorks() {
        UserResponse user = createEndUser("update-oldpw@e2e.test");
        UserRequest update = new UserRequest(null, "NewPass9!", null, null, null);
        userApi.updateUser(user.getUserId().getSystemID(), "update-oldpw@e2e.test", ENDUSER_PASSWORD, update);

        Response r = userApi.loginRaw(user.getUserId().getSystemID(), "update-oldpw@e2e.test", ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testLogin_blankPassword_returns401() {
        createEndUser("login-blankpw@e2e.test");
        Response r = userApi.loginRaw(SYSTEM_ID, "login-blankpw@e2e.test", "");
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testLogin_wrongCaseEmail_returns401() {
        createEndUser("caseSensitive@e2e.test");
        Response r = userApi.loginRaw(SYSTEM_ID, "CASESENSITIVE@e2e.test", ENDUSER_PASSWORD);
        assertThat(r.statusCode()).isEqualTo(401);
    }

    @Test
    void testUpdate_wrongSystemIDInPath_returns401() {
        UserResponse user = createEndUser("update-wrongsys@e2e.test");
        UserRequest update = new UserRequest(null, null, null, "ShouldNotApply", null);
        Response r = userApi.updateUserRaw("some.other.system", "update-wrongsys@e2e.test",
                ENDUSER_PASSWORD, update);
        assertThat(r.statusCode()).isEqualTo(401);
    }
}
