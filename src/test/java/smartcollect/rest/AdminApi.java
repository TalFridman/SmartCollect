package smartcollect.rest;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;

import smartcollect.boundaries.CommandBoundary;
import smartcollect.boundaries.UserBoundary;

public interface AdminApi {

	@DeleteExchange(url = "/users")
	void deleteAllUsers();

	@DeleteExchange(url = "/objects")
	void deleteAllObjects();

	@DeleteExchange(url = "/commands")
	void deleteAllCommands();

	@GetExchange(
			url = "/users",
			accept = {MediaType.APPLICATION_JSON_VALUE})
	List<UserBoundary> exportAllUsers();

	@GetExchange(
			url = "/commands",
			accept = {MediaType.APPLICATION_JSON_VALUE})
	List<CommandBoundary> exportAllCommands();
}
