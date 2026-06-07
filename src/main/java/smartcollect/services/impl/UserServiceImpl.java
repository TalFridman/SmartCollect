package smartcollect.services.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import smartcollect.boundaries.UserBoundary;
import smartcollect.boundaries.UserWithPasswordBoundary;
import smartcollect.converters.UserConverter;
import smartcollect.entities.Role;
import smartcollect.entities.UserEntity;
import smartcollect.errors.BadRequestException;
import smartcollect.errors.NotFoundException;
import smartcollect.repositories.UserRepository;
import smartcollect.services.UserService;

@Service
public class UserServiceImpl implements UserService {
	private UserRepository userRepository;
	private UserConverter userConverter;
	private String systemID;

	private Map<String, String> passwords;

	public UserServiceImpl(
			UserRepository userRepository,
			UserConverter userConverter,
			@Value("${spring.application.name}") String systemID) {
		this.userRepository = userRepository;
		this.userConverter = userConverter;
		this.systemID = systemID;
		this.passwords = new ConcurrentHashMap<>();
	}

	@Override
	public UserBoundary createUser(UserWithPasswordBoundary user) {
		if (user == null) {
			throw new BadRequestException("User must not be null");
		}

		if (user.getEmail() == null) {
			throw new BadRequestException("Email must not be null");
		}

		if (user.getPassword() == null) {
			throw new BadRequestException("Password must not be null");
		}

		if (user.getRole() == null) {
			throw new BadRequestException("Role must not be null");
		}

		if (user.getUsername() == null) {
			throw new BadRequestException("Username must not be null");
		}

		if (user.getAvatar() == null) {
			throw new BadRequestException("Avatar must not be null");
		}

		validateEmail(user.getEmail());
		validatePassword(user.getPassword());

		String internalId = this.systemID + "#" + user.getEmail();

		if (this.userRepository.existsById(internalId)) {
			Optional<UserEntity> existing = this.userRepository.findById(internalId);
			if (existing.isPresent()) {
				UserEntity ent = existing.get();
				if (ent.getPassword() == null) {
					ent.setPassword(user.getPassword());
					this.userRepository.save(ent);
					this.passwords.put(internalId, user.getPassword());
					return this.userConverter.toBoundary(ent);
				}
			}
			throw new BadRequestException("User already exists");
		}

		UserEntity entity = new UserEntity();
		entity.setId(internalId);
		entity.setSystemID(this.systemID);
		entity.setEmail(user.getEmail());
		entity.setRole(Role.valueOf(user.getRole()));
		entity.setUsername(user.getUsername());
		entity.setAvatar(user.getAvatar());
		entity.setPassword(user.getPassword());

		this.userRepository.save(entity);
		this.passwords.put(internalId, user.getPassword());

		return this.userConverter.toBoundary(entity);
	}

	@Override
	public UserBoundary login(String systemID, String userEmail, String password) {
		if (systemID == null) {
			throw new BadRequestException("SystemID must not be null");
		}

		if (userEmail == null) {
			throw new BadRequestException("User email must not be null");
		}

		if (password == null) {
			throw new BadRequestException("Password must not be null");
		}

		String internalId = systemID + "#" + userEmail;

		Optional<UserEntity> user = this.userRepository.findById(internalId);

		if (user.isEmpty()) {
			throw new NotFoundException("User does not exist");
		}

		String savedPassword = this.passwords.get(internalId);
		if (savedPassword == null) {
			savedPassword = user.get().getPassword();
			if (savedPassword != null) {
				this.passwords.put(internalId, savedPassword);
			}
		}

		if (savedPassword == null || !savedPassword.equals(password)) {
			throw new BadRequestException("Wrong password");
		}

		return this.userConverter.toBoundary(user.get());
	}

	@Override
	public void updateUser(String systemID, String userEmail, String password, UserWithPasswordBoundary update) {
		if (systemID == null) {
			throw new BadRequestException("SystemID must not be null");
		}

		if (userEmail == null) {
			throw new BadRequestException("User email must not be null");
		}

		if (password == null) {
			throw new BadRequestException("Password must not be null");
		}

		if (update == null) {
			throw new BadRequestException("Update must not be null");
		}

		String internalId = systemID + "#" + userEmail;

		Optional<UserEntity> existingUser = this.userRepository.findById(internalId);

		if (existingUser.isEmpty()) {
			throw new NotFoundException("User does not exist");
		}

		String savedPassword = this.passwords.get(internalId);
		if (savedPassword == null) {
			savedPassword = existingUser.get().getPassword();
			if (savedPassword != null) {
				this.passwords.put(internalId, savedPassword);
			}
		}

		if (savedPassword == null || !savedPassword.equals(password)) {
			throw new BadRequestException("Wrong password");
		}

		UserEntity entity = existingUser.get();

		/*
		 * חסימת שינוי email או systemID:
		 * לא משתמשים ב-update.getEmail()
		 * לא יוצרים userId חדש
		 * לא משנים את id
		 */

		if (update.getRole() != null) {
			entity.setRole(Role.valueOf(update.getRole()));
		}

		if (update.getUsername() != null) {
			entity.setUsername(update.getUsername());
		}

		if (update.getAvatar() != null) {
			entity.setAvatar(update.getAvatar());
		}

		if (update.getPassword() != null) {
			validatePassword(update.getPassword());
			entity.setPassword(update.getPassword());
			this.passwords.put(internalId, update.getPassword());
		}

		this.userRepository.save(entity);
	}

	@Override
	public Iterable<UserBoundary> getAllUsers() {
		return StreamSupport
				.stream(this.userRepository.findAll().spliterator(), false)
				.map(this.userConverter::toBoundary)
				.toList();
	}

	@Override
	public void deleteAllUsers() {
		this.userRepository.deleteAll();
		this.passwords.clear();
	}

	private void validateEmail(String email) {
		String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

		if (!email.matches(emailRegex)) {
			throw new BadRequestException("Invalid email format");
		}
	}

	private void validatePassword(String password) {
		if (password.length() < 5) {
			throw new BadRequestException("Password must be at least 5 characters long");
		}

		if (!password.matches(".*\\d.*")) {
			throw new BadRequestException("Password must contain at least one digit");
		}

		if (!password.matches(".*[^A-Za-z0-9].*")) {
			throw new BadRequestException("Password must contain at least one special character");
		}
	}
}
