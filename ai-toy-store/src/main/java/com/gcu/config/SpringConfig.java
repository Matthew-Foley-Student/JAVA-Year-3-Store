package com.gcu.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.gcu.business.InMemoryProductService;
import com.gcu.business.InMemoryUserService;
import com.gcu.business.ProductService;
import com.gcu.business.ProductServiceInterface;
import com.gcu.business.UserService;
import com.gcu.business.UserServiceInterface;
import com.gcu.data.ProductDataService;
import com.gcu.data.UserDataService;

// Milestone 3: Spring Beans and IoC (Inversion of Control)
// Instead of the controllers doing "new InMemoryUserService()", Spring creates the services here
// as beans and injects them into the controllers through their constructors (Dependency Injection).
// The controllers only know the interfaces, so switching to the database in Milestone 4 is just a
// property change in application.properties, with no controller code changes.
//
// Milestone 4: the database versions (UserService, ProductService) now use Spring JDBC data services
// (UserDataService, ProductDataService) and are the default. The in-memory versions are still here
// so the app can run without MySQL by setting the two properties back to true.
@Configuration
public class SpringConfig {

	// true = no database (Milestone 3), false = MySQL with Spring JDBC (Milestone 4, the default)
	@Value("${app.users.in-memory:false}")
	private boolean usersInMemory;

	@Value("${app.products.in-memory:false}")
	private boolean productsInMemory;

	// registration and login service
	// Milestone 6: also the UserDetailsService for Spring Security (see SecurityConfig),
	// and it gets the shared BCrypt PasswordEncoder bean injected
	@Bean(name = "userService", initMethod = "init", destroyMethod = "destroy")
	public UserServiceInterface getUserService(UserDataService userDataService, PasswordEncoder passwordEncoder) {
		if (usersInMemory) {
			return new InMemoryUserService(passwordEncoder);
		}
		return new UserService(userDataService, passwordEncoder);
	}

	// product creation module (create, view, update, delete products)
	@Bean(name = "productService", initMethod = "init", destroyMethod = "destroy")
	public ProductServiceInterface getProductService(ProductDataService productDataService) {
		if (productsInMemory) {
			return new InMemoryProductService();
		}
		return new ProductService(productDataService);
	}
}
