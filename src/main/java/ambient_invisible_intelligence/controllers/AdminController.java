package ambient_invisible_intelligence.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ambient_invisible_intelligence.boundaries.CommandBoundary;
import ambient_invisible_intelligence.boundaries.UserBoundary;
import ambient_invisible_intelligence.logic.CommandsService;
import ambient_invisible_intelligence.logic.ObjectsService;
import ambient_invisible_intelligence.logic.UsersService;

@RestController
@RequestMapping("/ambient-invisible-intelligence/admin")
public class AdminController {

	private UsersService userService;
	private ObjectsService objectService;
	private CommandsService commandService;

	public AdminController(
			UsersService userService,
			ObjectsService objectService,
			CommandsService commandService) {
		
		this.userService = userService;
		this.objectService = objectService;
		this.commandService = commandService;
	}

	@DeleteMapping("/users")
	public void deleteAllUsers(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    this.userService.deleteAllUsers(userSystemID, userEmail, userPassword);
	}

	@DeleteMapping("/objects")
	public void deleteAllObjects(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    this.objectService.deleteAllObjects(userSystemID, userEmail, userPassword);
	}

	@DeleteMapping("/commands")
	public void deleteAllCommands(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    this.commandService.deleteAllCommands(userSystemID, userEmail, userPassword);
	}

	@Deprecated
	@GetMapping(path = "/users", params = {"!size", "!page"})
	public List<UserBoundary> exportAllUsersDeprecated(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    throw new org.springframework.web.server.ResponseStatusException(
	        org.springframework.http.HttpStatus.BAD_REQUEST, 
	        "Deprecated endpoint. Please use pagination ('size' and 'page')."
	    );
	}

	@GetMapping("/users")
	public List<UserBoundary> exportAllUsers(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword,
	        @RequestParam(name = "size", required = false, defaultValue = "20") int size,
	        @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
	    return this.userService.getAllUsers(userSystemID, userEmail, userPassword, size, page);
	}

	@Deprecated
	@GetMapping(path = "/commands", params = {"!size", "!page"})
	public List<CommandBoundary> exportAllCommandsDeprecated(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    throw new org.springframework.web.server.ResponseStatusException(
	        org.springframework.http.HttpStatus.BAD_REQUEST, 
	        "Deprecated endpoint. Please use pagination ('size' and 'page')."
	    );
	}

	@GetMapping("/commands")
	public List<CommandBoundary> exportAllCommands(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword,
	        @RequestParam(name = "size", required = false, defaultValue = "20") int size,
	        @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
	    return this.commandService.getAllCommandsHistory(userSystemID, userEmail, userPassword, size, page);
	}
}