package com.gcu.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.gcu.security.AdminAuthorizationInterceptor;

/**
 * Configures role-based authorization for administrative routes.
 */
@Configuration
public class WebSecurityConfig implements WebMvcConfigurer {

    private final AdminAuthorizationInterceptor adminInterceptor;

    public WebSecurityConfig(
            AdminAuthorizationInterceptor adminInterceptor) {
        this.adminInterceptor = adminInterceptor;
    }

    /**
     * Protects product administration endpoints.
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/products", "/products/**");
    }
}
