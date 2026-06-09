package smartcollect.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import smartcollect.boundaries.ObjectBoundary;
import smartcollect.boundaries.ObjectChildIdBoundary;
import smartcollect.errors.NotFoundException;
import smartcollect.services.ObjectService;

@RestController
@RequestMapping("/ambient-invisible-intelligence/objects")
public class ObjectController {

	private ObjectService objectService;

	public ObjectController(ObjectService objectService) {
		this.objectService = objectService;
	}

	@PostMapping
	public ObjectBoundary createObject(
			@RequestHeader("API-Version") String apiVersion,
			@RequestBody ObjectBoundary object) {

		return this.objectService.createObject(object);
	}

	@PutMapping("/{systemID}/{objectId}")
	public void updateObject(
			@RequestHeader("API-Version") String apiVersion,
			@PathVariable("systemID") String systemID,
			@PathVariable("objectId") String objectId,
			@RequestBody ObjectBoundary update) {

		this.objectService.updateObject(systemID, objectId, update);
	}

	@GetMapping("/{systemID}/{objectId}")
	public ObjectBoundary getObject(
			@RequestHeader("API-Version") String apiVersion,
			@PathVariable("systemID") String systemID,
			@PathVariable("objectId") String objectId) {

		return this.objectService.getSpecificObject(systemID, objectId)
				.orElseThrow(() -> new NotFoundException("Object does not exist"));
	}

	@GetMapping
	public List<ObjectBoundary> getAllObjects(
			@RequestHeader("API-Version") String apiVersion) {

		return this.objectService.getAllObjects();
	}

	@PutMapping("/{parentSystemID}/{parentObjectId}/children")
	public void bindObjects(
			@RequestHeader("API-Version") String apiVersion,
			@PathVariable("parentSystemID") String parentSystemID,
			@PathVariable("parentObjectId") String parentObjectId,
			@RequestBody ObjectChildIdBoundary child) {

		String childSystemID = (String) child.getChildId().get("systemID");
		String childObjectId = (String) child.getChildId().get("objectId");
		this.objectService.bindObjects(parentSystemID, parentObjectId, childSystemID, childObjectId);
	}

	@GetMapping("/{parentSystemID}/{parentObjectId}/children")
	public List<ObjectBoundary> getChildren(
			@RequestHeader("API-Version") String apiVersion,
			@PathVariable("parentSystemID") String parentSystemID,
			@PathVariable("parentObjectId") String parentObjectId) {

		return this.objectService.getChildren(parentSystemID, parentObjectId);
	}

	@GetMapping("/{childSystemID}/{childObjectId}/parents")
	public List<ObjectBoundary> getParents(
			@RequestHeader("API-Version") String apiVersion,
			@PathVariable("childSystemID") String childSystemID,
			@PathVariable("childObjectId") String childObjectId) {

		return this.objectService.getParents(childSystemID, childObjectId);
	}
}
