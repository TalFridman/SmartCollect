package e2e.users;

import e2e.BaseTest;
import e2e.model.UserRequest;
import e2e.model.UserResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static e2e.TestConstants.*;
import static org.assertj.core.api.Assertions.assertThat;

public class UserCrudTests extends BaseTest {

    @Test
    void testCreateUser_returnsUserBoundaryWithSystemId() {
        UserResponse res = userApi.createUser(
                new UserRequest("alice@test.com", DEFAULT_PASSWORD, "END_USER", "Alice", "alice.png"));

        assertThat(res.getUserId()).isNotNull();
        assertThat(res.getUserId().getSystemID()).isNotBlank();
        assertThat(res.getUserId().getEmail()).isEqualTo("alice@test.com");
    }

    @Test
    void testCreateUser_systemIdMatchesApplicationName() {
        UserResponse res = userApi.createUser(
                new UserRequest("bob@test.com", DEFAULT_PASSWORD, "OPERATOR", "Bob", "bob.png"));

        assertThat(res.getUserId().getSystemID()).isEqualTo(SYSTEM_ID);
    }

    @Test
    void testCreateUser_thenLoginReturnsMatchingUser() {
        UserResponse created = userApi.createUser(
                new UserRequest("carol@test.com", DEFAULT_PASSWORD, "END_USER", "Carol", "carol.png"));

        UserResponse loggedIn = userApi.login(
                created.getUserId().getSystemID(), "carol@test.com", DEFAULT_PASSWORD);

        assertThat(loggedIn.getRole()).isEqualTo("END_USER");
        assertThat(loggedIn.getUsername()).isEqualTo("Carol");
        assertThat(loggedIn.getAvatar()).isEqualTo("carol.png");
        assertThat(loggedIn.getUserId().getEmail()).isEqualTo("carol@test.com");
    }

    @Test
    void testCreateManyUsers_adminGetAllReturnsAll() {
        userApi.createUser(new UserRequest("u1@test.com", DEFAULT_PASSWORD, "END_USER", "User1", "u1.png"));
        userApi.createUser(new UserRequest("u2@test.com", DEFAULT_PASSWORD, "END_USER", "User2", "u2.png"));
        userApi.createUser(new UserRequest("u3@test.com", DEFAULT_PASSWORD, "END_USER", "User3", "u3.png"));

        List<UserResponse> users = adminApi.getAllUsers(adminSystemId, ADMIN_EMAIL, ADMIN_PASSWORD, 20, 0);

        assertThat(users).extracting(u -> u.getUserId().getEmail())
                .contains("u1@test.com", "u2@test.com", "u3@test.com", ADMIN_EMAIL);
    }

    @Test
    void testUpdateUsername_loginReflectsNewUsername() {
        userApi.createUser(
                new UserRequest("dave@test.com", DEFAULT_PASSWORD, "END_USER", "Dave", "dave.png"));

        UserRequest update = new UserRequest(null, null, null, "DaveUpdated", null);
        userApi.updateUser(SYSTEM_ID, "dave@test.com", DEFAULT_PASSWORD, update);

        UserResponse loggedIn = userApi.login(SYSTEM_ID, "dave@test.com", DEFAULT_PASSWORD);
        assertThat(loggedIn.getUsername()).isEqualTo("DaveUpdated");
    }

    @Test
    void testUpdateRole_loginReflectsNewRole() {
        userApi.createUser(
                new UserRequest("eve@test.com", DEFAULT_PASSWORD, "END_USER", "Eve", "eve.png"));

        UserRequest update = new UserRequest(null, null, "OPERATOR", null, null);
        userApi.updateUser(SYSTEM_ID, "eve@test.com", DEFAULT_PASSWORD, update);

        UserResponse loggedIn = userApi.login(SYSTEM_ID, "eve@test.com", DEFAULT_PASSWORD);
        assertThat(loggedIn.getRole()).isEqualTo("OPERATOR");
    }

    @Test
    void testUpdate_emailFieldInBodyIsIgnored() {
        userApi.createUser(
                new UserRequest("frank@test.com", DEFAULT_PASSWORD, "END_USER", "Frank", "frank.png"));

        UserRequest update = new UserRequest("hacker@evil.com", null, null, "FrankNew", null);
        userApi.updateUser(SYSTEM_ID, "frank@test.com", DEFAULT_PASSWORD, update);

        // Original email still works — email change was silently ignored
        UserResponse loggedIn = userApi.login(SYSTEM_ID, "frank@test.com", DEFAULT_PASSWORD);
        assertThat(loggedIn.getUserId().getEmail()).isEqualTo("frank@test.com");
        assertThat(loggedIn.getUsername()).isEqualTo("FrankNew");
    }
}
