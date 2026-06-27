package ambient_invisible_intelligence.converters;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

import org.springframework.stereotype.Component;

import ambient_invisible_intelligence.boundaries.CommandBoundary;
import ambient_invisible_intelligence.data.CommandEntity;

@Component
public class CommandConverter {

	public CommandBoundary toBoundary(CommandEntity entity) {
		CommandBoundary boundary = new CommandBoundary();

		boundary.setInternalId(entity.getId());
		boundary.setCommandId(entity.getCommandId());
		boundary.setCommand(entity.getCommand());
		boundary.setTargetObject(entity.getTargetObject());

		if (entity.getCreationTimestamp() != null) {
			boundary.setCreationTimestamp(
					ZonedDateTime.ofInstant(
							entity.getCreationTimestamp().toInstant(),
							ZoneId.systemDefault()
					)
			);
		}

		boundary.setInvokedBy(entity.getInvokedBy());
		boundary.setCommandAttributes(entity.getCommandAttributes());

		return boundary;
	}

	public CommandEntity toEntity(CommandBoundary boundary) {
		CommandEntity entity = new CommandEntity();

		entity.setId(boundary.getInternalId());
		entity.setCommandId(boundary.getCommandId());
		entity.setCommand(boundary.getCommand());
		entity.setTargetObject(boundary.getTargetObject());

		if (boundary.getCreationTimestamp() != null) {
			entity.setCreationTimestamp(
					Date.from(boundary.getCreationTimestamp().toInstant())
			);
		}

		entity.setInvokedBy(boundary.getInvokedBy());
		entity.setCommandAttributes(boundary.getCommandAttributes());

		return entity;
	}
}
