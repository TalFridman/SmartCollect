package ambient_invisible_intelligence.controllers;

import java.util.List;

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
@RequestMapping("/ambient-invisible-intelligence/objects")
public class ObjectController {

	private ObjectsService objectService;

	public ObjectController(ObjectsService objectService) {
		this.objectService = objectService;
	}

	@PostMapping
	public ObjectBoundary createObject(
	        @RequestParam("userPassword") String userPassword,
	        @RequestBody ObjectBoundary object) {
	    return this.objectService.createObject(object, userPassword);
	}

	@PutMapping("/{systemID}/{objectId}")
	public void updateObject(
	        @PathVariable("systemID") String systemID,
	        @PathVariable("objectId") String objectId,
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword,
	        @RequestBody ObjectBoundary update) {
	    this.objectService.updateObject(systemID, objectId, update, userSystemID, userEmail, userPassword);
	}

	@GetMapping("/{systemID}/{objectId}")
	public ObjectBoundary getObject(
	        @PathVariable("systemID") String systemID,
	        @PathVariable("objectId") String objectId,
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    return this.objectService.getSpecificObject(systemID, objectId, userSystemID, userEmail, userPassword)
	            .orElseThrow(() -> new NotFoundException("Object does not exist"));
	}

	@Deprecated
	@GetMapping(params = {"!size", "!page"})
	public List<ObjectBoundary> getAllObjectsDeprecated(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    throw new org.springframework.web.server.ResponseStatusException(
	        org.springframework.http.HttpStatus.BAD_REQUEST, 
	        "Deprecated. Please use pagination ('size' and 'page')."
	    );
	}

	@GetMapping
	public List<ObjectBoundary> getAllObjects(
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword,
	        @RequestParam(name = "size", required = false, defaultValue = "20") int size,
	        @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
	    return this.objectService.getAllObjects(userSystemID, userEmail, userPassword, size, page);
	}

	@PutMapping("/{parentSystemID}/{parentObjectId}/children")
	public void bindObjects(
	        @PathVariable("parentSystemID") String parentSystemID,
	        @PathVariable("parentObjectId") String parentObjectId,
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword,
	        @RequestBody ObjectChildIdBoundary child) {
	    String childSystemID = (String) child.getChildId().get("systemID");
	    String childObjectId = (String) child.getChildId().get("objectId");
	    this.objectService.bindObjects(parentSystemID, parentObjectId, childSystemID, childObjectId,
	            userSystemID, userEmail, userPassword);
	}

	@Deprecated
	@GetMapping(path = "/{parentSystemID}/{parentObjectId}/children", params = {"!size", "!page"})
	public List<ObjectBoundary> getChildrenDeprecated(
	        @PathVariable("parentSystemID") String parentSystemID,
	        @PathVariable("parentObjectId") String parentObjectId,
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    throw new org.springframework.web.server.ResponseStatusException(
	        org.springframework.http.HttpStatus.BAD_REQUEST, "Deprecated. Use pagination."
	    );
	}

	@GetMapping("/{parentSystemID}/{parentObjectId}/children")
	public List<ObjectBoundary> getChildren(
	        @PathVariable("parentSystemID") String parentSystemID,
	        @PathVariable("parentObjectId") String parentObjectId,
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword,
	        @RequestParam(name = "size", required = false, defaultValue = "20") int size,
	        @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
	    return this.objectService.getChildren(parentSystemID, parentObjectId,
	            userSystemID, userEmail, userPassword, size, page);
	}

	@Deprecated
	@GetMapping(path = "/{childSystemID}/{childObjectId}/parents", params = {"!size", "!page"})
	public List<ObjectBoundary> getParentsDeprecated(
	        @PathVariable("childSystemID") String childSystemID,
	        @PathVariable("childObjectId") String childObjectId,
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword) {
	    throw new org.springframework.web.server.ResponseStatusException(
	        org.springframework.http.HttpStatus.BAD_REQUEST, "Deprecated. Use pagination."
	    );
	}

	@GetMapping("/{childSystemID}/{childObjectId}/parents")
	public List<ObjectBoundary> getParents(
	        @PathVariable("childSystemID") String childSystemID,
	        @PathVariable("childObjectId") String childObjectId,
	        @RequestParam("userSystemID") String userSystemID,
	        @RequestParam("userEmail") String userEmail,
	        @RequestParam("userPassword") String userPassword,
	        @RequestParam(name = "size", required = false, defaultValue = "20") int size,
	        @RequestParam(name = "page", required = false, defaultValue = "0") int page) {
	    return this.objectService.getParents(childSystemID, childObjectId,
	            userSystemID, userEmail, userPassword, size, page);
	}
}
