package ambient_invisible_intelligence.controllers;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ambient_invisible_intelligence.boundaries.ObjectBoundary;
import ambient_invisible_intelligence.boundaries.ObjectChildIdBoundary;
import ambient_invisible_intelligence.errors.NotFoundException;
import ambient_invisible_intelligence.logic.ObjectsService;

@RestController
@RequestMapping(path = {"/ambient-invisible-intelligence/objects"}, version = "1.4+")
public class ObjectController {

	private ObjectsService objectService;

	public ObjectController(ObjectsService objectService) {
		this.objectService = objectService;
	}

	@PostMapping(
			consumes = {MediaType.APPLICATION_JSON_VALUE},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public ObjectBoundary createObject(
	        @RequestParam(name = "userPassword", required = true) String userPassword,
	        @RequestBody ObjectBoundary object) {
	    return this.objectService.createObject(object, userPassword);
	}

	@PutMapping(
			path = {"/{systemID}/{objectId}"},
			consumes = {MediaType.APPLICATION_JSON_VALUE})
	public void updateObject(
	        @PathVariable("systemID") String systemID,
	        @PathVariable("objectId") String objectId,
	        @RequestParam(name = "userSystemID", required = true) String userSystemID,
	        @RequestParam(name = "userEmail", required = true)  String userEmail,
	        @RequestParam(name = "userPassword", required = true) String userPassword,
	        @RequestBody ObjectBoundary update) {
	    this.objectService.updateObject(systemID, objectId, update, userSystemID, userEmail, userPassword);
	}

	@GetMapping(
			path = {"/{systemID}/{objectId}"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public ObjectBoundary getObject(
	        @PathVariable("systemID") String systemID,
	        @PathVariable("objectId") String objectId,
	        @RequestParam(name = "userSystemID", required = true) String userSystemID,
	        @RequestParam(name = "userEmail", required = true)  String userEmail,
	        @RequestParam(name = "userPassword", required = true) String userPassword) {
	    return this.objectService.getSpecificObject(systemID, objectId, userSystemID, userEmail, userPassword)
	            .orElseThrow(() -> new NotFoundException("Object does not exist"));
	}

	@Deprecated
	@GetMapping(
			params = {"!size", "!page"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public ObjectBoundary[] getAllObjectsDeprecated(
	        @RequestParam(name = "userSystemID", required = true) String userSystemID,
	        @RequestParam(name = "userEmail", required = true)  String userEmail,
	        @RequestParam(name = "userPassword", required = true) String userPassword) {
	    throw new org.springframework.web.server.ResponseStatusException(
	        org.springframework.http.HttpStatus.BAD_REQUEST, 
	        "Deprecated. Please use pagination ('size' and 'page')."
	    );
	}

	@GetMapping(
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public ObjectBoundary[] getAllObjects(
	        @RequestParam(name = "userSystemID", required = true) String userSystemID,
	        @RequestParam(name = "userEmail", required = true)  String userEmail,
	        @RequestParam(name = "userPassword", required = true) String userPassword,
	        @RequestParam(name = "size", required = false, defaultValue = "20") int size,
	        @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
	    return this.objectService.getAllObjects(userSystemID, userEmail, userPassword, size, page).toArray(new ObjectBoundary[0]);
	}

	@PutMapping(
			path = {"/{parentSystemID}/{parentObjectId}/children"},
			consumes = {MediaType.APPLICATION_JSON_VALUE})
	public void bindObjects(
	        @PathVariable("parentSystemID") String parentSystemID,
	        @PathVariable("parentObjectId") String parentObjectId,
	        @RequestParam(name = "userSystemID", required = true) String userSystemID,
	        @RequestParam(name = "userEmail", required = true)  String userEmail,
	        @RequestParam(name = "userPassword", required = true) String userPassword,
	        @RequestBody ObjectChildIdBoundary child) {
		String childSystemID = child.getChildId().getSystemID();
		String childObjectId = child.getChildId().getObjectId();
	    this.objectService.bindObjects(parentSystemID, parentObjectId, childSystemID, childObjectId,
	            userSystemID, userEmail, userPassword);
	}

	@Deprecated
	@GetMapping(
			path = {"/{parentSystemID}/{parentObjectId}/children"},
			params = {"!size", "!page"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public ObjectBoundary[] getChildrenDeprecated(
	        @PathVariable("parentSystemID") String parentSystemID,
	        @PathVariable("parentObjectId") String parentObjectId,
	        @RequestParam(name = "userSystemID", required = true) String userSystemID,
	        @RequestParam(name = "userEmail", required = true)  String userEmail,
	        @RequestParam(name = "userPassword", required = true) String userPassword) {
	    throw new org.springframework.web.server.ResponseStatusException(
	        org.springframework.http.HttpStatus.BAD_REQUEST, "Deprecated. Use pagination."
	    );
	}

	@GetMapping(
			path = {"/{parentSystemID}/{parentObjectId}/children"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public ObjectBoundary[] getChildren(
	        @PathVariable("parentSystemID") String parentSystemID,
	        @PathVariable("parentObjectId") String parentObjectId,
	        @RequestParam(name = "userSystemID", required = true) String userSystemID,
	        @RequestParam(name = "userEmail", required = true)  String userEmail,
	        @RequestParam(name = "userPassword", required = true) String userPassword,
	        @RequestParam(name = "size", required = false, defaultValue = "20") int size,
	        @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
	    return this.objectService.getChildren(parentSystemID, parentObjectId,
	            userSystemID, userEmail, userPassword, size, page).toArray(new ObjectBoundary[0]);
	}

	@Deprecated
	@GetMapping(
			path = {"/{childSystemID}/{childObjectId}/parents"},
			params = {"!size", "!page"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public ObjectBoundary[] getParentsDeprecated(
	        @PathVariable("childSystemID") String childSystemID,
	        @PathVariable("childObjectId") String childObjectId,
	        @RequestParam(name = "userSystemID", required = true) String userSystemID,
	        @RequestParam(name = "userEmail", required = true)  String userEmail,
	        @RequestParam(name = "userPassword", required = true) String userPassword) {
	    throw new org.springframework.web.server.ResponseStatusException(
	        org.springframework.http.HttpStatus.BAD_REQUEST, "Deprecated. Use pagination."
	    );
	}

	@GetMapping(
			path = {"/{childSystemID}/{childObjectId}/parents"},
			produces = {MediaType.APPLICATION_JSON_VALUE})
	public ObjectBoundary[] getParents(
	        @PathVariable("childSystemID") String childSystemID,
	        @PathVariable("childObjectId") String childObjectId,
	        @RequestParam(name = "userSystemID", required = true) String userSystemID,
	        @RequestParam(name = "userEmail", required = true)  String userEmail,
	        @RequestParam(name = "userPassword", required = true) String userPassword,
	        @RequestParam(name = "size", required = false, defaultValue = "20") int size,
	        @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
	    return this.objectService.getParents(childSystemID, childObjectId,
	            userSystemID, userEmail, userPassword, size, page).toArray(new ObjectBoundary[0]);
	}
}
