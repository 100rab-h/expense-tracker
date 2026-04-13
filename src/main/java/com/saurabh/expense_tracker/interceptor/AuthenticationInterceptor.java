package com.saurabh.expense_tracker.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();

        // Define protected paths that require authentication
        boolean isProtectedPath = isProtectedPath(requestURI);

        if (isProtectedPath) {
            // Check if user is authenticated
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated()) {
                // User is not authenticated, redirect to login
                response.sendRedirect(request.getContextPath() + "/user-login");
                return false;
            }

            Object principal = authentication.getPrincipal();
            if (principal != null && "anonymousUser".equals(principal.toString())) {
                // Anonymous user, redirect to login
                response.sendRedirect(request.getContextPath() + "/user-login");
                return false;
            }
        }

        return true; // Continue with the request
    }

    /**
     * Determine if the requested path requires authentication
     */
    private boolean isProtectedPath(String uri) {
        // Paths that do NOT require authentication
        String[] publicPaths = {
                "/user-login",
                "/process-login",
                "/register",
                "/",
                "/css/",
                "/js/",
                "/images/"
        };

        // Check if URI matches any public path
        for (String path : publicPaths) {
            if (uri.startsWith(path)) {
                return false;
            }
        }

        // All other paths require authentication
        return true;
    }

}

