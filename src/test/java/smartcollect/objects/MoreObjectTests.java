package smartcollect.objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;

import smartcollect.TestContainersConfiguration;
import smartcollect.boundaries.ObjectBoundary;
import smartcollect.boundaries.UserBoundary;
import smartcollect.boundaries.UserWithPasswordBoundary;
import smartcollect.rest.AdminApi;
import smartcollect.rest.ObjectApi;
import smartcollect.rest.UserApi;

@Import(TestContainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT)
public class MoreObjectTests {

	private UserApi userApi;
	private ObjectApi objectApi;
	private AdminApi adminApi;

	private UserBoundary testUser;

	@Autowired
	public void setApis(UserApi userApi, ObjectApi objectApi, AdminApi adminApi) {
		this.userApi = userApi;
		this.objectApi = objectApi;
		this.adminApi = adminApi;
	}

	@BeforeEach
	@AfterEach
	public void tearDown() {
		this.adminApi.deleteAllObjects();
		this.adminApi.deleteAllUsers();
	}

	@BeforeEach
	public void setup() {
		this.testUser = this.userApi.createUser(
				new UserWithPasswordBoundary(
						"creator@example.com", "Passw0rd!", "END_USER", "Creator", "avatar.png"));
	}

	private ObjectBoundary buildValidObject() {
		String systemID = (String) this.testUser.getUserId().get("systemID");

		Map<String, Object> userId = new HashMap<>();
		userId.put("superapp", systemID);
		userId.put("email", "creator@example.com");

		Map<String, Object> createdBy = new HashMap<>();
		createdBy.put("userId", userId);

		ObjectBoundary obj = new ObjectBoundary();
		obj.setType("Sensor");
		obj.setAlias("TestAlias");
		obj.setActive(true);
		obj.setCreatedBy(createdBy);
		obj.setMoreAttributes(Collections.singletonMap("info", "test"));
		return obj;
	}

	@Test
	public void testObjectCreationFailsWithMissingType() throws Exception {
		// Given: the server is up and running

		// When: I POST an object without the required "type" field
		ObjectBoundary invalid = buildValidObject();
		invalid.setType(null);

		// Then: the server returns an error status code (4xx)
		assertThatThrownBy(() -> this.objectApi.createObject(invalid))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testCreateObjectAndGetAllObjectsFromServer() throws Exception {
		// Given: the server is up and running and there is no data in it

		// When: I POST a new object
		ObjectBoundary created = this.objectApi.createObject(buildValidObject());

		// Then: the object is stored in DB and there is only one
		assertThat(this.objectApi.getAllObjects())
				.hasSize(1)
				.usingRecursiveFieldByFieldElementComparator()
				.containsExactly(created);
	}
}
