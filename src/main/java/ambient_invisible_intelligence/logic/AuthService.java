package ambient_invisible_intelligence.logic;

import org.springframework.stereotype.Service;

import ambient_invisible_intelligence.data.UserEntity;
import ambient_invisible_intelligence.data.UserRole;
import ambient_invisible_intelligence.errors.BadRequestException;
import ambient_invisible_intelligence.errors.ForbiddenException;
import ambient_invisible_intelligence.errors.NotFoundException;
import ambient_invisible_intelligence.errors.UnauthorizedException;
import ambient_invisible_intelligence.repositories.UserRepository;

@Service
public class AuthService {
	private UserRepository userRepository;

	public AuthService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public UserEntity authenticate(String systemID, String email, String password) {
		if (systemID == null || systemID.trim().isEmpty()) {
			throw new BadRequestException("User systemID must not be empty");
		}

		if (email == null || email.trim().isEmpty()) {
			throw new BadRequestException("User email must not be empty");
		}

		if (password == null || password.trim().isEmpty()) {
			throw new BadRequestException("User password must not be empty");
		}

		String internalId = systemID + "#" + email;

		UserEntity user = this.userRepository.findById(internalId)
				.orElseThrow(() -> new NotFoundException("User does not exist"));

		if (!password.equals(user.getPassword())) {
			throw new UnauthorizedException("Wrong password");
		}

		return user;
	}

	public UserEntity requireAdmin(String systemID, String email, String password) {
		UserEntity user = authenticate(systemID, email, password);

		if (user.getRole() != UserRole.ADMIN) {
			throw new ForbiddenException("Only ADMIN can perform this action");
		}

		return user;
	}
}