package ambient_invisible_intelligence.objects;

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

import ambient_invisible_intelligence.TestContainersConfiguration;
import ambient_invisible_intelligence.boundaries.ObjectBoundary;
import ambient_invisible_intelligence.boundaries.UserBoundary;
import ambient_invisible_intelligence.boundaries.UserWithPasswordBoundary;
import ambient_invisible_intelligence.rest.AdminApi;
import ambient_invisible_intelligence.rest.ObjectApi;
import ambient_invisible_intelligence.rest.UserApi;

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
		obj.setStatus("ACTIVE");
		obj.setActive(true);
		obj.setCreatedBy(createdBy);
		obj.setMoreAttributes(Collections.singletonMap("info", "test"));
		return obj;
	}

	@Test
	public void testObjectCreationFailsWithMissingType() throws Exception {
		// Given
		ObjectBoundary invalid = buildValidObject();
		invalid.setType(null);

		// Then
		assertThatThrownBy(() -> this.objectApi.createObject(invalid))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testObjectCreationFailsWithBlankType() throws Exception {
		// Given
		ObjectBoundary invalid = buildValidObject();
		invalid.setType("");

		// Then
		assertThatThrownBy(() -> this.objectApi.createObject(invalid))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testObjectCreationFailsWithWhitespaceOnlyType() throws Exception {
		// Given
		ObjectBoundary invalid = buildValidObject();
		invalid.setType("   ");

		// Then
		assertThatThrownBy(() -> this.objectApi.createObject(invalid))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testObjectCreationFailsWithMissingAlias() throws Exception {
		// Given
		ObjectBoundary invalid = buildValidObject();
		invalid.setAlias(null);

		// Then
		assertThatThrownBy(() -> this.objectApi.createObject(invalid))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testObjectCreationFailsWithBlankAlias() throws Exception {
		// Given
		ObjectBoundary invalid = buildValidObject();
		invalid.setAlias("");

		// Then
		assertThatThrownBy(() -> this.objectApi.createObject(invalid))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testObjectCreationFailsWithWhitespaceOnlyAlias() throws Exception {
		// Given
		ObjectBoundary invalid = buildValidObject();
		invalid.setAlias("   ");

		// Then
		assertThatThrownBy(() -> this.objectApi.createObject(invalid))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testObjectCreationFailsWithMissingStatus() throws Exception {
		// Given
		ObjectBoundary invalid = buildValidObject();
		invalid.setStatus(null);

		// Then
		assertThatThrownBy(() -> this.objectApi.createObject(invalid))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testObjectCreationFailsWithBlankStatus() throws Exception {
		// Given
		ObjectBoundary invalid = buildValidObject();
		invalid.setStatus("");

		// Then
		assertThatThrownBy(() -> this.objectApi.createObject(invalid))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testObjectCreationFailsWithWhitespaceOnlyStatus() throws Exception {
		// Given
		ObjectBoundary invalid = buildValidObject();
		invalid.setStatus("   ");

		// Then
		assertThatThrownBy(() -> this.objectApi.createObject(invalid))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testCreateObjectAndGetAllObjectsFromServer() throws Exception {
		// Given

		// When
		ObjectBoundary created = this.objectApi.createObject(buildValidObject());

		// Then
		assertThat(this.objectApi.getAllObjects())
				.hasSize(1)
				.usingRecursiveFieldByFieldElementComparator()
				.containsExactly(created);
	}

	@Test
	public void testCreatedObjectReturnsStatus() throws Exception {
		// When
		ObjectBoundary created = this.objectApi.createObject(buildValidObject());

		// Then
		assertThat(created.getStatus()).isEqualTo("ACTIVE");
	}
}