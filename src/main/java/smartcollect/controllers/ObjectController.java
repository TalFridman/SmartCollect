package smartcollect.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import smartcollect.boundaries.ObjectBoundary;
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
		
		return this.objectService.getObject(systemID, objectId);
	}

	@GetMapping
	public Iterable<ObjectBoundary> getAllObjects(
			@RequestHeader("API-Version") String apiVersion) {
		
		return this.objectService.getAllObjects();
	}
}