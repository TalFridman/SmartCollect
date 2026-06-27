package ambient_invisible_intelligence.users;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
public class MoreUserTests {

	private UserApi userApi;
	private AdminApi adminApi;

	@Autowired
	public void setApis(UserApi userApi, AdminApi adminApi) {
		this.userApi = userApi;
		this.adminApi = adminApi;
	}

	@BeforeEach
	@AfterEach
	public void tearDown() {
		this.adminApi.deleteAllUsers();
	}

	@Test
	public void testUserCreationFailsWithMissingFields() throws Exception {
		// Given: the server is up and running

		// When: I POST a new User without a required field (email is missing)
		UserWithPasswordBoundary invalidUser = new UserWithPasswordBoundary();
		invalidUser.setPassword("Passw0rd!");
		invalidUser.setRole("END_USER");
		invalidUser.setUsername("TestUser");
		invalidUser.setAvatar("avatar.png");
		// email is intentionally not set

		// Then: the server returns an error status code (4xx)
		assertThatThrownBy(() -> this.userApi.createUser(invalidUser))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testCreateUserAndGetAllUsersFromServer() throws Exception {
		// Given: the server is up and running
		//        And there is no data in it

		// When: I POST a new user
		UserBoundary created = this.userApi.createUser(
				new UserWithPasswordBoundary(
						"single@example.com", "Passw0rd!", "END_USER", "SingleUser", "avatar.png"));

		// Then: the user is stored in DB and there is only one
		assertThat(this.adminApi.exportAllUsers())
				.hasSize(1)
				.usingRecursiveFieldByFieldElementComparator()
				.containsExactly(created);
	}
}
