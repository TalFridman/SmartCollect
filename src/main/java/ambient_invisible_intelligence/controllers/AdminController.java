package ambient_invisible_intelligence.controllers;

import org.springframework.http.MediaType;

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
@RequestMapping(path = {"/ambient-invisible-intelligence/admin"}, version = "1.4+")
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

	@DeleteMapping(
			path = {"/users"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public void deleteAllUsers(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    this.userService.deleteAllUsers(userSystemID, userEmail, userPassword);
	}

	@DeleteMapping(path = {"/objects"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public void deleteAllObjects(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    this.objectService.deleteAllObjects(userSystemID, userEmail, userPassword);
	}

	@DeleteMapping(path = {"/commands"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public void deleteAllCommands(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    this.commandService.deleteAllCommands(userSystemID, userEmail, userPassword);
	}

	@Deprecated
	@GetMapping(path = {"/users"},
			params = {"!size", "!page"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public UserBoundary[] exportAllUsersDeprecated(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    throw new org.springframework.web.server.ResponseStatusException(
	        org.springframework.http.HttpStatus.BAD_REQUEST, 
	        "Deprecated endpoint. Please use pagination ('size' and 'page')."
	    );
	}

	@GetMapping(path = {"/users"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public UserBoundary[] exportAllUsers(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword,
	        @RequestParam(name = "size", required = false, defaultValue = "20") int size,
	        @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
	    return this.userService.getAllUsers(userSystemID, userEmail, userPassword, size, page).toArray(new UserBoundary[0]);
	}

	@Deprecated
	@GetMapping(path = {"/commands"},
			params = {"!size", "!page"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public CommandBoundary[] exportAllCommandsDeprecated(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    throw new org.springframework.web.server.ResponseStatusException(
	        org.springframework.http.HttpStatus.BAD_REQUEST, 
	        "Deprecated endpoint. Please use pagination ('size' and 'page')."
	    );
	}

	@GetMapping(path = {"/commands"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public CommandBoundary[] exportAllCommands(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword,
	        @RequestParam(name = "size", required = false, defaultValue = "20") int size,
	        @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
	    return this.commandService.getAllCommandsHistory(userSystemID, userEmail, userPassword, size, page).toArray(new CommandBoundary[0]);
	}
}