package com.gcu.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.gcu.data.entity.User;

// Milestone 6: what Spring Security keeps for the logged in user.
// It wraps the row from the users table so the controllers can get the user's id
// with @AuthenticationPrincipal instead of reading "userId" out of the HttpSession like before.
// The role column (CUSTOMER or ADMIN) becomes the authority ROLE_CUSTOMER or ROLE_ADMIN.
public class AppUserDetails implements UserDetails {

	private static final long serialVersionUID = 1L;

	private final Long id;
	private final String username;
	private final String passwordHash;
	private final String firstName;
	private final String role;

	public AppUserDetails(User user) {
		this.id = user.getId();
		// older accounts may not have a username yet, so fall back to the email
		this.username = user.getUsername() != null ? user.getUsername() : user.getEmail();
		this.passwordHash = user.getPasswordHash();
		this.firstName = user.getFirstName();
		this.role = user.getRole() == null ? "CUSTOMER" : user.getRole().trim().toUpperCase();
	}

	public Long getId() {
		return id;
	}

	public String getFirstName() {
		return firstName;
	}

	public String getRole() {
		return role;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + role));
	}

	// the BCrypt hash from users.password_hash. Spring Security's PasswordEncoder checks the
	// typed password against it, so the plain text password is never stored or compared in SQL
	@Override
	public String getPassword() {
		return passwordHash;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
}
