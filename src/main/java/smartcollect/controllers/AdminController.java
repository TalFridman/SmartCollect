package smartcollect.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import smartcollect.boundaries.CommandBoundary;
import smartcollect.boundaries.UserBoundary;
import smartcollect.services.CommandService;
import smartcollect.services.ObjectService;
import smartcollect.services.UserService;

@RestController
@RequestMapping("/ambient-invisible-intelligence/admin")
public class AdminController {

	private UserService userService;
	private ObjectService objectService;
	private CommandService commandService;

	public AdminController(
			UserService userService,
			ObjectService objectService,
			CommandService commandService) {
		
		this.userService = userService;
		this.objectService = objectService;
		this.commandService = commandService;
	}

	@DeleteMapping("/users")
	public void deleteAllUsers(
			@RequestHeader("API-Version") String apiVersion) {
		
		this.userService.deleteAllUsers();
	}

	@DeleteMapping("/objects")
	public void deleteAllObjects(
			@RequestHeader("API-Version") String apiVersion) {
		
		this.objectService.deleteAllObjects();
	}

	@DeleteMapping("/commands")
	public void deleteAllCommands(
			@RequestHeader("API-Version") String apiVersion) {
		
		this.commandService.deleteAllCommands();
	}

	@GetMapping("/users")
	public List<UserBoundary> exportAllUsers(
			@RequestHeader("API-Version") String apiVersion) {

		return this.userService.getAllUsers();
	}

	@GetMapping("/commands")
	public List<CommandBoundary> exportAllCommands(
			@RequestHeader("API-Version") String apiVersion) {

		return this.commandService.getAllCommandsHistory();
	}
}