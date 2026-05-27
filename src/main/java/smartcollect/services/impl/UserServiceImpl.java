package smartcollect.services.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import smartcollect.boundaries.UserBoundary;
import smartcollect.boundaries.UserWithPasswordBoundary;
import smartcollect.errors.BadRequestException;
import smartcollect.errors.NotFoundException;
import smartcollect.repositories.UserRepository;
import smartcollect.services.UserService;

@Service
public class UserServiceImpl implements UserService {
	private UserRepository userRepository;
	private String systemID;

	private Map<String, String> passwords;

	public UserServiceImpl(
			UserRepository userRepository,
			@Value("${spring.application.name}") String systemID) {
		this.userRepository = userRepository;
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
			throw new BadRequestException("User already exists");
		}

		Map<String, Object> userId = new HashMap<>();
		userId.put("email", user.getEmail());
		userId.put("systemID", this.systemID);

		UserBoundary rv = new UserBoundary();
		rv.setId(internalId);
		rv.setUserId(userId);
		rv.setRole(user.getRole());
		rv.setUsername(user.getUsername());
		rv.setAvatar(user.getAvatar());

		this.userRepository.save(rv);
		this.passwords.put(internalId, user.getPassword());

		return rv;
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

		Optional<UserBoundary> user = this.userRepository.findById(internalId);

		if (user.isEmpty()) {
			throw new NotFoundException("User does not exist");
		}

		String savedPassword = this.passwords.get(internalId);

		if (savedPassword == null || !savedPassword.equals(password)) {
			throw new BadRequestException("Wrong password");
		}

		return user.get();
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

		Optional<UserBoundary> existingUser = this.userRepository.findById(internalId);

		if (existingUser.isEmpty()) {
			throw new NotFoundException("User does not exist");
		}

		String savedPassword = this.passwords.get(internalId);

		if (savedPassword == null || !savedPassword.equals(password)) {
			throw new BadRequestException("Wrong password");
		}

		UserBoundary user = existingUser.get();

		/*
		 * חסימת שינוי email או systemID:
		 * לא משתמשים ב-update.getEmail()
		 * לא יוצרים userId חדש
		 * לא משנים את id
		 */
		user.setId(internalId);

		Map<String, Object> protectedUserId = new HashMap<>();
		protectedUserId.put("email", userEmail);
		protectedUserId.put("systemID", systemID);
		user.setUserId(protectedUserId);

		if (update.getRole() != null) {
			user.setRole(update.getRole());
		}

		if (update.getUsername() != null) {
			user.setUsername(update.getUsername());
		}

		if (update.getAvatar() != null) {
			user.setAvatar(update.getAvatar());
		}

		if (update.getPassword() != null) {
			validatePassword(update.getPassword());
			this.passwords.put(internalId, update.getPassword());
		}

		this.userRepository.save(user);
	}

	@Override
	public Iterable<UserBoundary> getAllUsers() {
		return this.userRepository.findAll();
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