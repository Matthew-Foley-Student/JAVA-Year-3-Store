package com.gcu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.gcu.business.UserServiceInterface;

// Milestone 6: Spring Security
// - login and logout are handled by Spring Security instead of AccountController and the HttpSession
// - the "userService" bean (UserServiceInterface extends UserDetailsService) loads the user
//   from the users table, and the BCrypt PasswordEncoder below checks the password against password_hash
// - the home, shop, info, login and sign-up pages stay public, everything else needs a login
// - the product admin pages (/products/**) need the ADMIN role
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	// one BCrypt encoder for the whole app: registration uses it to hash new passwords,
	// and Spring Security uses it to check passwords at login
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, UserServiceInterface userService)
			throws Exception {
		http
			.userDetailsService(userService)
			.authorizeRequests(auth -> auth
				// static files (CSS, images, JavaScript) and the error page
				.antMatchers("/css/**", "/images/**", "/js/**", "/favicon.ico", "/error").permitAll()
				// pages anyone can see without an account
				.antMatchers("/", "/home", "/shop", "/shop/**", "/about-us", "/help-faqs", "/contact-us",
						"/access-denied").permitAll()
				// registration and login
				.antMatchers("/login", "/sign-up").permitAll()
				// creating, updating and deleting products is for admins only
				.antMatchers("/products", "/products/**").hasRole("ADMIN")
				// account, cart, checkout and anything else need a logged in user
				.anyRequest().authenticated())
			.formLogin(form -> form
				.loginPage("/login")              // our own Thymeleaf login page
				.loginProcessingUrl("/login")     // Spring Security handles the POST
				.usernameParameter("username")    // the field holds a username or an email
				.passwordParameter("password")
				.defaultSuccessUrl("/account")
				.failureUrl("/login?error")
				.permitAll())
			.logout(logout -> logout
				.logoutUrl("/logout")             // POST with the CSRF token (see header.html)
				.logoutSuccessUrl("/login?logout")
				.invalidateHttpSession(true)
				.deleteCookies("JSESSIONID")
				.permitAll())
			// logged in but not allowed (for example a CUSTOMER opening /products)
			.exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));
		// CSRF protection stays on (the default). Thymeleaf adds the hidden _csrf field
		// to every form that uses th:action, so the existing forms keep working.
		return http.build();
	}
}
