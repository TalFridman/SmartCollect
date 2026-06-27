package ambient_invisible_intelligence.users;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;

import ambient_invisible_intelligence.TestContainersConfiguration;
import ambient_invisible_intelligence.boundaries.UserBoundary;
import ambient_invisible_intelligence.boundaries.UserWithPasswordBoundary;
import ambient_invisible_intelligence.rest.AdminApi;
import ambient_invisible_intelligence.rest.UserApi;

@Import(TestContainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT)
class UserTests {

	private UserApi userApi;
	private AdminApi adminApi;

	@Autowired
	public void setApis(UserApi userApi, AdminApi adminApi) {
		this.userApi = userApi;
		this.adminApi = adminApi;
	}

	@BeforeEach
	public void setup() {
		this.adminApi.deleteAllUsers();
	}

	@AfterEach
	public void tearDown() {
		this.adminApi.deleteAllUsers();
	}

	@Test
	void contextLoads() {
	}

	@Test
	public void testCreateUserAndLoginByEmail() throws Exception {
		// Given: the server is up and running

		// When: I POST a new User
		UserWithPasswordBoundary newUser = new UserWithPasswordBoundary(
				"test@example.com", "Passw0rd!", "END_USER", "TestUser", "avatar.png");

		UserBoundary created = this.userApi.createUser(newUser);

		// Then: the user can be retrieved via login and matches what was created
		String systemID = (String) created.getUserId().get("systemID");
		assertThat(this.userApi.login(systemID, "test@example.com", "Passw0rd!"))
				.usingRecursiveComparison()
				.isEqualTo(created);
	}

	@Test
	public void testCreateManyUsersAndGetThemAll() throws Exception {
		// Given: the server is up and running
		//        And 5 users are created on the server
		List<UserBoundary> expected =
				IntStream.range(0, 5)
				.mapToObj(i -> this.userApi.createUser(
						new UserWithPasswordBoundary(
								"user" + i + "@example.com",
								"Passw0rd!",
								"END_USER",
								"User " + i,
								"avatar" + i + ".png"
						)))
				.toList();

		// When: I GET all users from the admin endpoint
		// Then: all 5 users are returned
		assertThat(this.adminApi.exportAllUsers())
				.usingRecursiveFieldByFieldElementComparator()
				.containsExactlyInAnyOrderElementsOf(expected);
	}

	@Test
	public void testUpdateUserAndValidateItIsModifiedInDB() throws Exception {
		// Given: the server contains a user with username "OriginalName"
		UserBoundary created = this.userApi.createUser(
				new UserWithPasswordBoundary(
						"update@example.com", "Passw0rd!", "END_USER", "OriginalName", "avatar.png"));

		String systemID = (String) created.getUserId().get("systemID");

		// When: I PUT an update with a new username
		UserWithPasswordBoundary update = new UserWithPasswordBoundary();
		update.setUsername("UpdatedName");
		this.userApi.updateUser(systemID, "update@example.com", "Passw0rd!", update);

		// Then: the user's username is updated in DB
		assertThat(this.userApi.login(systemID, "update@example.com", "Passw0rd!"))
				.extracting(UserBoundary::getUsername)
				.isEqualTo("UpdatedName");
	}
	
	@Test
	public void testCreateUserWithBlankUsernameFails() throws Exception {
		UserWithPasswordBoundary user = new UserWithPasswordBoundary(
				"blankusername@example.com", "Passw0rd!", "END_USER", "   ", "avatar.png");

		try {
			this.userApi.createUser(user);
			assertThat(false).isTrue();
		} catch (Exception e) {
			assertThat(e.getMessage()).contains("400");
		}
	}

	@Test
	public void testCreateUserWithBlankAvatarFails() throws Exception {
		UserWithPasswordBoundary user = new UserWithPasswordBoundary(
				"blankavatar@example.com", "Passw0rd!", "END_USER", "User", "   ");

		try {
			this.userApi.createUser(user);
			assertThat(false).isTrue();
		} catch (Exception e) {
			assertThat(e.getMessage()).contains("400");
		}
	}
}
