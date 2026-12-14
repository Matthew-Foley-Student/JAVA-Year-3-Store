package com.gcu.security;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.gcu.business.UserServiceInterface;
import com.gcu.data.entity.User;

/**
 * Enforces administrator authorization for protected
 * product management routes.
 *
 * The authenticated user's role is retrieved from the
 * configured user service rather than trusted from
 * client-supplied data.
 */
@Component
public class AdminAuthorizationInterceptor implements HandlerInterceptor {

    private final UserServiceInterface userService;

    public AdminAuthorizationInterceptor(UserServiceInterface userService) {
        this.userService = userService;
    }

    /**
     * Validates the authenticated session and administrator role
     * before allowing access to protected controller methods.
     */
    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("userId") instanceof Long)) {

            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        Long userId = (Long) session.getAttribute("userId");
        User user = userService.getUser(userId);

        if (user == null) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Administrator access is required.");
            return false;
        }

        return true;
    }
}
