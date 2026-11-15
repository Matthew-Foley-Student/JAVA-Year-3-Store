package com.gcu.business;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.gcu.data.UserDataService;
import com.gcu.data.entity.User;
import com.gcu.model.SignUpForm;

// Milestone 4: database version of registration and login (MySQL users table)
// uses UserDataService, which runs the SQL with Spring JDBC (JdbcTemplate)
// turned on with app.users.in-memory=false in application.properties (the default now)
// needs the username column from Dominick's ai_toy_store_milestone2_updates.sql script
// SpringConfig creates this class as the "userService" bean (IoC), so it has no @Service
public class UserService implements UserServiceInterface {

	private final UserDataService userDataService;
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	public UserService(UserDataService userDataService) {
		this.userDataService = userDataService;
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

	// login: look the user up by username or email, then check the password against the BCrypt hash
	@Override
	public User login(String usernameOrEmail, String password) {
		String key = usernameOrEmail.trim();
		// if it has an @ it's an email, otherwise treat it as a username
		User user = key.contains("@")
				? userDataService.findByEmail(key.toLowerCase())
				: userDataService.findByUsername(key);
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
