package smartcollect.converters;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import smartcollect.boundaries.UserBoundary;
import smartcollect.entities.UserEntity;
import smartcollect.entities.UserRole;

@Component
public class UserConverter {

	public UserBoundary toBoundary(UserEntity entity) {
		UserBoundary boundary = new UserBoundary();

		boundary.setId(entity.getId());

		Map<String, Object> userId = new HashMap<>();
		userId.put("email", entity.getEmail());
		userId.put("systemID", entity.getSystemID());
		boundary.setUserId(userId);

		if (entity.getRole() != null) {
			boundary.setRole(entity.getRole().name());
		}

		boundary.setUsername(entity.getUsername());
		boundary.setAvatar(entity.getAvatar());

		return boundary;
	}

	public UserEntity toEntity(UserBoundary boundary) {
		UserEntity entity = new UserEntity();

		entity.setId(boundary.getId());

		if (boundary.getUserId() != null) {
			entity.setEmail((String) boundary.getUserId().get("email"));
			entity.setSystemID((String) boundary.getUserId().get("systemID"));
		}

		if (boundary.getRole() != null) {
			entity.setRole(UserRole.valueOf(boundary.getRole()));
		}

		entity.setUsername(boundary.getUsername());
		entity.setAvatar(boundary.getAvatar());

		return entity;
	}
}
