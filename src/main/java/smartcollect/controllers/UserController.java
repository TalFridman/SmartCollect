package smartcollect.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import smartcollect.boundaries.UserBoundary;
import smartcollect.boundaries.UserWithPasswordBoundary;
import smartcollect.services.UserService;

@RestController
@RequestMapping("/ambient-invisible-intelligence/users")
public class UserController {
	
	private UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@PostMapping
	public UserBoundary createUser(
			@RequestHeader("API-Version") String apiVersion,
			@RequestBody UserWithPasswordBoundary user) {
		
		return this.userService.createUser(user);
	}

	@GetMapping("/login/{systemID}/{userEmail}")
	public UserBoundary login(
			@RequestHeader("API-Version") String apiVersion,
			@PathVariable("systemID") String systemID,
			@PathVariable("userEmail") String userEmail,
			@RequestParam("password") String password) {
		
		return this.userService.login(systemID, userEmail, password);
	}

	@PutMapping("/{systemID}/{userEmail}")
	public void updateUser(
			@RequestHeader("API-Version") String apiVersion,
			@PathVariable("systemID") String systemID,
			@PathVariable("userEmail") String userEmail,
			@RequestParam("password") String password,
			@RequestBody UserWithPasswordBoundary update) {
		
		this.userService.updateUser(systemID, userEmail, password, update);
	}
}