package ambient_invisible_intelligence.objects;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;

import ambient_invisible_intelligence.TestContainersConfiguration;
import ambient_invisible_intelligence.boundaries.ObjectBoundary;
import ambient_invisible_intelligence.boundaries.ObjectChildIdBoundary;
import ambient_invisible_intelligence.boundaries.UserBoundary;
import ambient_invisible_intelligence.boundaries.UserWithPasswordBoundary;
import ambient_invisible_intelligence.rest.AdminApi;
import ambient_invisible_intelligence.rest.ObjectApi;
import ambient_invisible_intelligence.rest.UserApi;

@Import(TestContainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT)
class ObjectTests {

	private UserApi userApi;
	private ObjectApi objectApi;
	private AdminApi adminApi;
	private RecursiveComparisonConfiguration config;

	private UserBoundary testUser;

	@Autowired
	public void setApis(UserApi userApi, ObjectApi objectApi, AdminApi adminApi) {
		this.userApi = userApi;
		this.objectApi = objectApi;
		this.adminApi = adminApi;
		this.config = new RecursiveComparisonConfiguration();
		this.config.registerComparatorForType((t1, t2) -> {
			long l = t1.toInstant().toEpochMilli() - t2.toInstant().toEpochMilli();
			if (l > 0L) return 1;
			else if (l < 0L) return -1;
			else return 0;
		}, ZonedDateTime.class);
	}

	@BeforeEach
	public void setup() {
		this.adminApi.deleteAllObjects();
		this.adminApi.deleteAllUsers();
		this.testUser = this.userApi.createUser(
				new UserWithPasswordBoundary(
						"creator@example.com", "Passw0rd!", "END_USER", "Creator", "avatar.png"));
	}

	@AfterEach
	public void tearDown() {
		this.adminApi.deleteAllObjects();
		this.adminApi.deleteAllUsers();
	}

	private ObjectBoundary buildObject(String type, String alias) {
		String systemID = (String) this.testUser.getUserId().get("systemID");

		Map<String, Object> userId = new HashMap<>();
		userId.put("superapp", systemID);
		userId.put("email", "creator@example.com");

		Map<String, Object> createdBy = new HashMap<>();
		createdBy.put("userId", userId);

		ObjectBoundary obj = new ObjectBoundary();
		obj.setType(type);
		obj.setAlias(alias);
		obj.setStatus("ACTIVE");
		obj.setActive(true);
		obj.setCreatedBy(createdBy);
		obj.setMoreAttributes(Collections.singletonMap("info", "test"));
		return obj;
	}

	@Test
	void contextLoads() {
	}

	@Test
	public void testCreateObjectAndGetItById() throws Exception {
		// Given: the server is up and running and a valid user exists

		// When: I POST a new Object
		ObjectBoundary created = this.objectApi.createObject(buildObject("Sensor", "TempSensor"));

		String systemID = (String) created.getObjectId().get("systemID");
		String objectId = (String) created.getObjectId().get("id");

		// Then: the object can be retrieved by its ID and matches what was stored
		assertThat(this.objectApi.getObject(systemID, objectId))
				.usingRecursiveComparison(this.config)
				.isEqualTo(created);
	}

	@Test
	public void testCreateManyObjectsAndGetThemAll() throws Exception {
		// Given: the server contains 5 objects
		List<ObjectBoundary> expected =
				IntStream.range(0, 5)
				.mapToObj(i -> this.objectApi.createObject(buildObject("Type" + i, "Alias" + i)))
				.toList();

		// When: I GET all objects
		// Then: all 5 objects are returned
		assertThat(this.objectApi.getAllObjects())
				.usingRecursiveFieldByFieldElementComparator(this.config)
				.containsExactlyInAnyOrderElementsOf(expected);
	}

	@Test
	public void testUpdateObjectAndValidateItIsModifiedInDB() throws Exception {
		// Given: the server contains an object with alias "OldAlias"
		ObjectBoundary created = this.objectApi.createObject(buildObject("Sensor", "OldAlias"));

		String systemID = (String) created.getObjectId().get("systemID");
		String objectId = (String) created.getObjectId().get("id");

		// When: I PUT an update with alias "NewAlias"
		ObjectBoundary update = new ObjectBoundary();
		update.setAlias("NewAlias");
		this.objectApi.updateObject(systemID, objectId, update);

		// Then: the alias is changed in the DB
		assertThat(this.objectApi.getObject(systemID, objectId))
				.extracting(ObjectBoundary::getAlias)
				.isEqualTo("NewAlias");
	}

	@Test
	public void testBindObjectsAndGetChildren() throws Exception {
		// Given: two objects exist on the server
		ObjectBoundary parent = this.objectApi.createObject(buildObject("Parent", "ParentAlias"));
		ObjectBoundary child  = this.objectApi.createObject(buildObject("Child",  "ChildAlias"));

		String parentSystemID = (String) parent.getObjectId().get("systemID");
		String parentObjectId = (String) parent.getObjectId().get("id");
		String childSystemID  = (String) child.getObjectId().get("systemID");
		String childObjectId  = (String) child.getObjectId().get("id");

		// When: I bind the child to the parent
		ObjectChildIdBoundary childRef = new ObjectChildIdBoundary();
		Map<String, Object> childIdMap = new HashMap<>();
		childIdMap.put("systemID", childSystemID);
		childIdMap.put("objectId", childObjectId);
		childRef.setChildId(childIdMap);
		this.objectApi.bindObjects(parentSystemID, parentObjectId, childRef);

		// Then: getChildren returns the child object
		assertThat(this.objectApi.getChildren(parentSystemID, parentObjectId))
				.usingRecursiveFieldByFieldElementComparator(this.config)
				.containsExactly(child);
	}
	
	
	
	@Test
	public void testCreateObjectWithBlankAliasFails() throws Exception {
		ObjectBoundary object = buildObject("Sensor", "   ");

		try {
			this.objectApi.createObject(object);
			assertThat(false).isTrue();
		} catch (Exception e) {
			assertThat(e.getMessage()).contains("400");
		}
	}

	@Test
	public void testCreateObjectWithBlankTypeFails() throws Exception {
		ObjectBoundary object = buildObject("   ", "Alias");

		try {
			this.objectApi.createObject(object);
			assertThat(false).isTrue();
		} catch (Exception e) {
			assertThat(e.getMessage()).contains("400");
		}
	}

	@Test
	public void testCreateObjectWithMissingStatusFails() throws Exception {
		ObjectBoundary object = buildObject("Sensor", "Alias");
		object.setStatus(null);

		try {
			this.objectApi.createObject(object);
			assertThat(false).isTrue();
		} catch (Exception e) {
			assertThat(e.getMessage()).contains("400");
		}
	}

	@Test
	public void testCreateObjectWithBlankStatusFails() throws Exception {
		ObjectBoundary object = buildObject("Sensor", "Alias");
		object.setStatus("   ");

		try {
			this.objectApi.createObject(object);
			assertThat(false).isTrue();
		} catch (Exception e) {
			assertThat(e.getMessage()).contains("400");
		}
	}
	
	
}
