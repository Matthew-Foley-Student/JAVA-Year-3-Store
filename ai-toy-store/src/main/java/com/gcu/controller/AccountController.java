package com.gcu.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.gcu.business.OrderService;
import com.gcu.business.UserServiceInterface;
import com.gcu.data.entity.User;
import com.gcu.model.LoginForm;
import com.gcu.model.SignUpForm;
import com.gcu.security.AppUserDetails;

// Milestone 6: Spring Security now handles login (POST /login) and logout (POST /logout),
// see SecurityConfig. This controller only shows the login page, handles registration,
// and shows the account page for the logged in user (@AuthenticationPrincipal).
// Before Milestone 6 the logged in user was kept in the HttpSession as "userId".
@Controller
public class AccountController {

	private final UserServiceInterface userService;
	private final OrderService orderService;

	// Spring injects the "userService" bean from SpringConfig (Dependency Injection),
	// so this controller never has to create or pick the service itself
	@Autowired
	public AccountController(UserServiceInterface userService, OrderService orderService) {
		this.userService = userService;
		this.orderService = orderService;
	}

	@GetMapping("/sign-up")
	public String signUpForm(Model model) {
		model.addAttribute("title", "Sign Up");
		model.addAttribute("signUpForm", new SignUpForm());
		return "sign-up";
	}

	@PostMapping("/sign-up")
	public String signUp(@Valid @ModelAttribute SignUpForm signUpForm, BindingResult result, Model model,
			HttpServletRequest request) {
		if (signUpForm.getEmail() != null && userService.emailTaken(signUpForm.getEmail())) {
			result.rejectValue("email", "duplicate", "An account with that email already exists");
		}
		if (signUpForm.getUsername() != null && userService.usernameTaken(signUpForm.getUsername())) {
			result.rejectValue("username", "duplicate", "That username is already taken");
		}
		if (result.hasErrors()) {
			model.addAttribute("title", "Sign Up");
			return "sign-up";
		}
		// the password is hashed with BCrypt inside register() before it is saved
		User user = userService.register(signUpForm);
		logIn(request, user);
		return "redirect:/account";
	}

	// shows the login page. The form posts to /login, which Spring Security handles:
	// it calls userService.loadUserByUsername() and checks the password with BCrypt.
	// ?error, ?logout and ?denied messages are shown by login.html
	@GetMapping("/login")
	public String loginForm(Model model) {
		model.addAttribute("title", "Login");
		model.addAttribute("loginForm", new LoginForm());
		return "login";
	}

	// SecurityConfig only lets logged in users reach this page
	@GetMapping("/account")
	public String account(@AuthenticationPrincipal AppUserDetails principal, Model model) {
		User user = userService.getUser(principal.getId());
		if (user == null) {
			// the account is gone (for example the in-memory list was reset by a restart)
			SecurityContextHolder.clearContext();
			return "redirect:/login";
		}
		model.addAttribute("title", "My Account");
		model.addAttribute("user", user);
		model.addAttribute("orders", orderService.getOrdersForUser(user.getId()));
		return "account";
	}

	// shown when a logged in user opens a page their role can't use (see SecurityConfig)
	@GetMapping("/access-denied")
	public String accessDenied(Model model) {
		model.addAttribute("title", "Access Denied");
		return "access-denied";
	}

	// logs the new user in right after sign-up so they don't have to type their password again.
	// this is the same thing Spring Security does after a successful form login.
	private void logIn(HttpServletRequest request, User user) {
		AppUserDetails principal = new AppUserDetails(user);
		Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
		SecurityContext context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(auth);
		SecurityContextHolder.setContext(context);
		// new session id after login (prevents session fixation), then save the login in the session
		HttpSession session = request.getSession(true);
		request.changeSessionId();
		session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
	}
}
