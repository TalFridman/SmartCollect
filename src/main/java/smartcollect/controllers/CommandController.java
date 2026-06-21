package smartcollect.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import smartcollect.boundaries.CommandBoundary;
import smartcollect.services.CommandService;

@RestController
@RequestMapping("/ambient-invisible-intelligence/commands")
public class CommandController {
	
	private CommandService commandService;

	public CommandController(CommandService commandService) {
		this.commandService = commandService;
	}

	@PostMapping
	public List<Object> invokeCommand(
	        @RequestParam("userPassword") String userPassword,
	        @RequestBody CommandBoundary command) {
	    return this.commandService.invokeCommand(command, userPassword);
	}
}