package smartcollect.services;

import org.springframework.stereotype.Service;

import smartcollect.entities.UserEntity;
import smartcollect.entities.UserRole;
import smartcollect.errors.BadRequestException;
import smartcollect.errors.ForbiddenException;
import smartcollect.errors.NotFoundException;
import smartcollect.errors.UnauthorizedException;
import smartcollect.repositories.UserRepository;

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