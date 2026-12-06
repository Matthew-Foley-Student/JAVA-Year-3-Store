package com.gcu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;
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
// Milestone 7: a second filter chain for the REST API (/api/**) that uses HTTP Basic
// authentication against the same users table and BCrypt encoder (see apiSecurityFilterChain)
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	// one BCrypt encoder for the whole app: registration uses it to hash new passwords,
	// and Spring Security uses it to check passwords at login
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/**
	 * Milestone 7: security for the REST API (everything under /api/**).
	 *
	 * Spring Security checks the filter chains in @Order, so this one runs first and only
	 * handles /api/** requests. Everything else falls through to the web page chain below.
	 *
	 * - every API call needs a logged in user, there are no public API endpoints
	 * - the login is HTTP Basic: the client sends "Authorization: Basic base64(username:password)"
	 *   on every request. The "userService" bean loads the user from the MySQL users table
	 *   (by username or email) and the BCrypt PasswordEncoder checks the password against password_hash
	 * - any role (CUSTOMER or ADMIN) can read products
	 * - no session or JSESSIONID cookie is made (STATELESS), so each request is checked on its own
	 * - a missing or wrong login gets 401 Unauthorized with a WWW-Authenticate: Basic header
	 *   instead of a redirect to the HTML login page
	 *
	 * @param http          the HttpSecurity builder Spring gives us
	 * @param userService   loads users from the database for Spring Security
	 * @return the filter chain for /api/**
	 * @throws Exception if the configuration is invalid
	 */
	@Bean
	@Order(1)
	public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http, UserServiceInterface userService)
			throws Exception {
		// what the browser shows in its login popup, and what gets sent back on a 401
		BasicAuthenticationEntryPoint entryPoint = new BasicAuthenticationEntryPoint();
		entryPoint.setRealmName("AI Toy Store API");
		entryPoint.afterPropertiesSet();

		http
			.antMatcher("/api/**")                     // this chain only applies to the REST API
			.userDetailsService(userService)           // users come from the MySQL users table
			.authorizeRequests(auth -> auth
				.anyRequest().authenticated())         // all REST APIs must be secured
			.httpBasic(basic -> basic
				.authenticationEntryPoint(entryPoint))
			.exceptionHandling(ex -> ex
				.authenticationEntryPoint(entryPoint))
			.sessionManagement(session -> session
				.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			// CSRF protects forms that rely on a session cookie. The API has no session and the
			// credentials are sent on every request, so CSRF tokens don't apply here.
			// It stays on for all the Thymeleaf pages in the chain below.
			.csrf(csrf -> csrf.disable());
		return http.build();
	}

	/**
	 * Milestone 6: security for the web pages (form login, logout, roles).
	 * Milestone 7: now @Order(2) so the /api/** chain above gets checked first.
	 */
	@Bean
	@Order(2)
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
