package ambient_invisible_intelligence.commands;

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
public class MoreCommandTests {

	private UserApi userApi;
	private ObjectApi objectApi;
	private CommandApi commandApi;
	private AdminApi adminApi;

	private UserBoundary testUser;
	private ObjectBoundary testObject;

	@Autowired
	public void setApis(UserApi userApi, ObjectApi objectApi, CommandApi commandApi, AdminApi adminApi) {
		this.userApi = userApi;
		this.objectApi = objectApi;
		this.commandApi = commandApi;
		this.adminApi = adminApi;
	}

	@BeforeEach
	@AfterEach
	public void tearDown() {
		this.adminApi.deleteAllCommands();
		this.adminApi.deleteAllObjects();
		this.adminApi.deleteAllUsers();
	}

	@BeforeEach
	public void setup() {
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
		obj.setActive(true);
		obj.setStatus("ACTIVE");
		obj.setCreatedBy(createdBy);
		obj.setMoreAttributes(Collections.emptyMap());

		this.testObject = this.objectApi.createObject(obj);
	}

	private CommandBoundary buildValidCommand() {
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
		cmd.setCommand("activate");
		cmd.setInvokedBy(invokedBy);
		cmd.setTargetObject(targetObject);
		cmd.setCommandAttributes(Collections.singletonMap("key", "value"));
		return cmd;
	}

	@Test
	public void testCommandInvocationFailsWithMissingCommandName() throws Exception {
		// Given: the server is up and running

		// When: I POST a command without the required "command" field
		CommandBoundary invalid = buildValidCommand();
		invalid.setCommand(null);

		// Then: the server returns an error status code (4xx)
		assertThatThrownBy(() -> this.commandApi.invokeCommand(invalid))
				.isInstanceOf(Exception.class)
				.extracting("statusCode.4xxClientError")
				.isEqualTo(true);
	}

	@Test
	public void testInvokeCommandAndHistoryHasExactlyOneEntry() throws Exception {
		// Given: the server is up and running and there are no commands in history

		// When: I POST a single command
		this.commandApi.invokeCommand(buildValidCommand());

		// Then: the admin history contains exactly one command
		assertThat(this.adminApi.exportAllCommands()).hasSize(1);
	}
}
