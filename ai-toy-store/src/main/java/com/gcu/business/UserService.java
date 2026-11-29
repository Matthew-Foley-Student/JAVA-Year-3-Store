package com.gcu.business;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.gcu.data.UserDataService;
import com.gcu.data.entity.User;
import com.gcu.model.SignUpForm;
import com.gcu.security.AppUserDetails;

// Milestone 4: database version of registration and login (MySQL users table)
// uses UserDataService, which runs the SQL with Spring JDBC (JdbcTemplate)
// turned on with app.users.in-memory=false in application.properties (the default now)
// Milestone 6: also the UserDetailsService Spring Security uses to log users in
// needs the username column from Dominick's ai_toy_store_milestone2_updates.sql script
// SpringConfig creates this class as the "userService" bean (IoC), so it has no @Service
public class UserService implements UserServiceInterface {

	private final UserDataService userDataService;
	// Milestone 6: the BCrypt PasswordEncoder bean from SecurityConfig, injected by SpringConfig
	private final PasswordEncoder passwordEncoder;

	public UserService(UserDataService userDataService, PasswordEncoder passwordEncoder) {
		this.userDataService = userDataService;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void init() {
		System.out.println("UserService.init(): users are saved in MySQL with Spring JDBC");
	}

	@Override
	public void destroy() {
		System.out.println("UserService.destroy()");
	}

	@Override
	public boolean emailTaken(String email) {
		return userDataService.emailExists(email.trim().toLowerCase());
	}

	@Override
	public boolean usernameTaken(String username) {
		return userDataService.usernameExists(username.trim());
	}

	// registration: hash the password and insert the user
	@Override
	public User register(SignUpForm form) {
		User user = new User();
		user.setFirstName(form.getFirstName().trim());
		user.setLastName(form.getLastName().trim());
		user.setEmail(form.getEmail().trim().toLowerCase());
		user.setPhone(form.getPhone().trim());
		user.setUsername(form.getUsername().trim());
		user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
		return userDataService.create(user);
	}

	// look the user up by username or email with a parameterized query (no SQL string building)
	@Override
	public User findUser(String usernameOrEmail) {
		if (usernameOrEmail == null || usernameOrEmail.isBlank()) {
			return null;
		}
		String key = usernameOrEmail.trim();
		// if it has an @ it's an email, otherwise treat it as a username
		return key.contains("@")
				? userDataService.findByEmail(key.toLowerCase())
				: userDataService.findByUsername(key);
	}

	// Milestone 6: Spring Security calls this when the login form is posted.
	// It only loads the user; Spring Security then checks the typed password against
	// password_hash with the BCrypt PasswordEncoder and logs the user in if it matches.
	@Override
	public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
		User user = findUser(usernameOrEmail);
		if (user == null) {
			throw new UsernameNotFoundException("No account for " + usernameOrEmail);
		}
		return new AppUserDetails(user);
	}

	// checks a password directly (used by the tests; the login page uses Spring Security)
	@Override
	public User login(String usernameOrEmail, String password) {
		User user = findUser(usernameOrEmail);
		if (user != null && passwordEncoder.matches(password, user.getPasswordHash())) {
			return user;
		}
		return null;
	}

	@Override
	public User getUser(Long id) {
		return userDataService.findById(id);
	}
}
