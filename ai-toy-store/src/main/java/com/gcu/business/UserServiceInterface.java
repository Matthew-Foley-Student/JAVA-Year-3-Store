package com.gcu.business;

import org.springframework.security.core.userdetails.UserDetailsService;

import com.gcu.data.entity.User;
import com.gcu.model.SignUpForm;

// the controller only talks to this interface, so we can swap how users are stored
// Milestone 2 and 3: InMemoryUserService (no database)
// Milestone 4: UserService (MySQL) by setting app.users.in-memory=false
// SpringConfig decides which one gets created as the "userService" bean
// Milestone 6: it also extends Spring Security's UserDetailsService, so SecurityConfig can use the
// same bean to load a user by username or email when someone logs in
public interface UserServiceInterface extends UserDetailsService {

	boolean emailTaken(String email);

	boolean usernameTaken(String username);

	User register(SignUpForm form);

	// returns the user if the username (or email) and password match, otherwise null
	// Milestone 6: the login page now goes through Spring Security (loadUserByUsername),
	// this is still used by the tests to check a password directly
	User login(String usernameOrEmail, String password);

	// finds a user by username or email (an @ means email), or null if there isn't one
	User findUser(String usernameOrEmail);

	User getUser(Long id);

	// Spring calls these when it creates and destroys the bean (see SpringConfig)
	void init();

	void destroy();
}
