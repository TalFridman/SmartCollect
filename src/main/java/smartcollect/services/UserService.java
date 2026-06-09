package smartcollect.services;

import java.util.List;
import java.util.Optional;

import smartcollect.boundaries.UserBoundary;

public interface UserService {
	UserBoundary createUser(UserBoundary user, String newPassword);
	Optional<UserBoundary> loginUser(String systemID, String userEmail, String password);
	void updateUser(String systemID, String userEmail, String existingPassword, UserBoundary update, String updatedPassword);
	List<UserBoundary> getAllUsers();
	void deleteAllUsers();
}
