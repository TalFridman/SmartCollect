package ambient_invisible_intelligence.rest;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PostExchange;
import org.springframework.web.service.annotation.PutExchange;

import ambient_invisible_intelligence.boundaries.ObjectBoundary;
import ambient_invisible_intelligence.boundaries.ObjectChildIdBoundary;

public interface ObjectApi {

	@PostExchange(
			contentType = MediaType.APPLICATION_JSON_VALUE,
			accept = {MediaType.APPLICATION_JSON_VALUE})
	ObjectBoundary createObject(@RequestBody ObjectBoundary object);

	@GetExchange(
			url = "/{systemID}/{objectId}",
			accept = {MediaType.APPLICATION_JSON_VALUE})
	ObjectBoundary getObject(
			@PathVariable("systemID") String systemID,
			@PathVariable("objectId") String objectId);

	@GetExchange(
			url = "",
			accept = {MediaType.APPLICATION_JSON_VALUE})
	List<ObjectBoundary> getAllObjects();

	@PutExchange(url = "/{systemID}/{objectId}")
	void updateObject(
			@PathVariable("systemID") String systemID,
			@PathVariable("objectId") String objectId,
			@RequestBody ObjectBoundary update);

	@PutExchange(
			url = "/{parentSystemID}/{parentObjectId}/children",
			contentType = MediaType.APPLICATION_JSON_VALUE)
	void bindObjects(
			@PathVariable("parentSystemID") String parentSystemID,
			@PathVariable("parentObjectId") String parentObjectId,
			@RequestBody ObjectChildIdBoundary child);

	@GetExchange(
			url = "/{parentSystemID}/{parentObjectId}/children",
			accept = {MediaType.APPLICATION_JSON_VALUE})
	List<ObjectBoundary> getChildren(
			@PathVariable("parentSystemID") String parentSystemID,
			@PathVariable("parentObjectId") String parentObjectId);
}
