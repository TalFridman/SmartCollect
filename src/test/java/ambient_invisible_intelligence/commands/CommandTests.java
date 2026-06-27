package ambient_invisible_intelligence.commands;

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
import ambient_invisible_intelligence.boundaries.CommandBoundary;
import ambient_invisible_intelligence.boundaries.ObjectBoundary;
import ambient_invisible_intelligence.boundaries.UserBoundary;
import ambient_invisible_intelligence.boundaries.UserWithPasswordBoundary;
import ambient_invisible_intelligence.rest.AdminApi;
import ambient_invisible_intelligence.rest.CommandApi;
import ambient_invisible_intelligence.rest.ObjectApi;
import ambient_invisible_intelligence.rest.UserApi;

@Import(TestContainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT)
class CommandTests {

	private UserApi userApi;
	private ObjectApi objectApi;
	private CommandApi commandApi;
	private AdminApi adminApi;
	private RecursiveComparisonConfiguration config;

	private UserBoundary testUser;
	private ObjectBoundary testObject;

	@Autowired
	public void setApis(UserApi userApi, ObjectApi objectApi, CommandApi commandApi, AdminApi adminApi) {
		this.userApi = userApi;
		this.objectApi = objectApi;
		this.commandApi = commandApi;
		this.adminApi = adminApi;
		this.config = new RecursiveComparisonConfiguration();
		this.config.registerComparatorForType((t1, t2) -> {
			long l = t1.toInstant().toEpochMilli() - t2.toInstant().toEpochMilli();
			if (l > 0L)
				return 1;
			else if (l < 0L)
				return -1;
			else
				return 0;
		}, ZonedDateTime.class);
	}

	@BeforeEach
	public void setup() {
		this.adminApi.deleteAllCommands();
		this.adminApi.deleteAllObjects();
		this.adminApi.deleteAllUsers();

		// Commands require an existing user and an existing object
		this.testUser = this.userApi.createUser(
				new UserWithPasswordBoundary(
						"invoker@example.com", "Passw0rd!", "END_USER", "Invoker", "avatar.png"));

		String systemID = (String) this.testUser.getUserId().get("systemID");

		Map<String, Object> userId = new HashMap<>();
		userId.put("superapp", systemID);
		userId.put("email", "invoker@example.com");

		Map<String, Object> createdBy = new HashMap<>();
		createdBy.put("userId", userId);

		ObjectBoundary obj = new ObjectBoundary();
		obj.setType("Device");
		obj.setAlias("TestDevice");
		obj.setStatus("ACTIVE");
		obj.setActive(true);
		obj.setCreatedBy(createdBy);
		obj.setMoreAttributes(Collections.emptyMap());

		this.testObject = this.objectApi.createObject(obj);
	}

	@AfterEach
	public void tearDown() {
		this.adminApi.deleteAllCommands();
		this.adminApi.deleteAllObjects();
		this.adminApi.deleteAllUsers();
	}

	private CommandBoundary buildCommand(String commandName) {
		String systemID = (String) this.testUser.getUserId().get("systemID");
		String objectUUID = (String) this.testObject.getObjectId().get("id");
		String objectSystemID = (String) this.testObject.getObjectId().get("systemID");

		Map<String, Object> userId = new HashMap<>();
		userId.put("superapp", systemID);
		userId.put("email", "invoker@example.com");

		Map<String, Object> invokedBy = new HashMap<>();
		invokedBy.put("userId", userId);

		Map<String, Object> objectIdMap = new HashMap<>();
		objectIdMap.put("systemID", objectSystemID);
		objectIdMap.put("objectId", objectUUID);

		Map<String, Object> targetObject = new HashMap<>();
		targetObject.put("objectId", objectIdMap);

		CommandBoundary cmd = new CommandBoundary();
		cmd.setCommand(commandName);
		cmd.setInvokedBy(invokedBy);
		cmd.setTargetObject(targetObject);
		cmd.setCommandAttributes(Collections.singletonMap("key", "value"));
		return cmd;
	}

	@Test
	void contextLoads() {
	}

	@Test
	public void testInvokeCommandAndVerifyItIsStoredInHistory() throws Exception {
		// Given: the server is up, a user and an object exist

		// When: I POST a command
		List<CommandBoundary> result = this.commandApi.invokeCommand(buildCommand("activate"));

		// Then: the response contains the invoked command
		assertThat(result).hasSize(1);
		assertThat(result.get(0).getCommand()).isEqualTo("activate");

		// And: it is stored in the admin command history
		assertThat(this.adminApi.exportAllCommands())
				.hasSize(1)
				.usingRecursiveFieldByFieldElementComparator(this.config)
				.containsExactlyInAnyOrderElementsOf(result);
	}

	@Test
	public void testInvokeMultipleCommandsAndVerifyAllInHistory() throws Exception {
		// Given: the server is up, a user and an object exist
		// And: 3 commands are invoked
		List<CommandBoundary> expected =
				IntStream.range(0, 3)
						.mapToObj(i -> this.commandApi.invokeCommand(buildCommand("command" + i)).get(0))
						.toList();

		// When: I GET all commands from admin history
		// Then: all 3 commands are present
		assertThat(this.adminApi.exportAllCommands())
				.usingRecursiveFieldByFieldElementComparator(this.config)
				.containsExactlyInAnyOrderElementsOf(expected);
	}

	@Test
	public void testInvokeCommandWithMissingCommandFails() throws Exception {
		// Given: a command without a command string
		CommandBoundary invalid = buildCommand(null);

		// Then: the server returns a client error status code
		try {
			this.commandApi.invokeCommand(invalid);
			assertThat(false).isTrue();
		} catch (Exception e) {
			assertThat(e.getMessage()).contains("400");
		}
	}

	@Test
	public void testInvokeCommandWithBlankCommandFails() throws Exception {
		// Given: a command with an empty command string
		CommandBoundary invalid = buildCommand("");

		// Then: the server returns a client error status code
		try {
			this.commandApi.invokeCommand(invalid);
			assertThat(false).isTrue();
		} catch (Exception e) {
			assertThat(e.getMessage()).contains("400");
		}
	}

	@Test
	public void testInvokeCommandWithWhitespaceOnlyCommandFails() throws Exception {
		// Given: a command with a whitespace-only command string
		CommandBoundary invalid = buildCommand("   ");

		// Then: the server returns a client error status code
		try {
			this.commandApi.invokeCommand(invalid);
			assertThat(false).isTrue();
		} catch (Exception e) {
			assertThat(e.getMessage()).contains("400");
		}
	}
}