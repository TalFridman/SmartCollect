package smartcollect.services;

import smartcollect.boundaries.UserBoundary;
import smartcollect.boundaries.UserWithPasswordBoundary;

public interface UserService {
	UserBoundary createUser(UserWithPasswordBoundary user);
	UserBoundary login(String systemID, String userEmail, String password);
	void updateUser(String systemID, String userEmail, String password, UserWithPasswordBoundary update);
	Iterable<UserBoundary> getAllUsers();
	void deleteAllUsers();
}