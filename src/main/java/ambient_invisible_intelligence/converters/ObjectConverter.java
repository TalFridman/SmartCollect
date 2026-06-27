package ambient_invisible_intelligence.converters;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import org.springframework.stereotype.Component;

import ambient_invisible_intelligence.boundaries.ObjectBoundary;
import ambient_invisible_intelligence.data.ObjectEntity;

@Component
public class ObjectConverter {

	// Convert from DB (Entity) to external representation (Boundary)
	public ObjectBoundary toBoundary(ObjectEntity entity) {
		ObjectBoundary boundary = new ObjectBoundary();

		boundary.setId(entity.getId());
		boundary.setType(entity.getType());
		boundary.setAlias(entity.getAlias());
		boundary.setStatus(entity.getStatus());
		boundary.setActive(entity.getActive());

		boundary.setLocation(entity.getLocation());
		boundary.setMoreAttributes(entity.getMoreAttributes());

		// Handle the complex ObjectId field
		boundary.setObjectId(entity.getObjectId());

		// Handle the complex CreatedBy field
		boundary.setCreatedBy(entity.getCreatedBy());

		// Date conversion: from MongoDB Date back to JSON ZonedDateTime
		if (entity.getCreationTimestamp() != null) {
			boundary.setCreatedTimestamp(
					ZonedDateTime.ofInstant(
							entity.getCreationTimestamp().toInstant(),
							ZoneId.systemDefault()
					)
			);
		}

		return boundary;
	}

	// Convert from external representation (Boundary) to DB (Entity)
	public ObjectEntity toEntity(ObjectBoundary boundary) {
		ObjectEntity entity = new ObjectEntity();

		entity.setId(boundary.getId());
		boundary.setType(entity.getType());
		boundary.setAlias(entity.getAlias());
		boundary.setStatus(entity.getStatus());
		boundary.setActive(entity.getActive());

		entity.setLocation(boundary.getLocation());
		entity.setMoreAttributes(boundary.getMoreAttributes());

		// Map complex fields (MongoDB easily stores Maps and nested objects)
		entity.setObjectId(boundary.getObjectId());
		entity.setCreatedBy(boundary.getCreatedBy());

		// Date conversion: from client's ZonedDateTime to the Date required by MongoDB
		if (boundary.getCreatedTimestamp() != null) {
			entity.setCreationTimestamp(
					Date.from(boundary.getCreatedTimestamp().toInstant())
			);
		}

		return entity;
	}
}
