package com.myproject.MineCart_App.Filter;

import com.myproject.MineCart_App.Entities.Role;
import com.myproject.MineCart_App.Entities.User;
import com.myproject.MineCart_App.Repositories.UserRepository;
import com.myproject.MineCart_App.Services.AuthService;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@WebFilter(urlPatterns = {"/api/*", "/admin/*"})
@Component
public class AuthenticationFilter implements Filter {

    private static final Logger logger =
            LoggerFactory.getLogger(AuthenticationFilter.class);

    private final AuthService authService;
    private final UserRepository userRepository;

    private static final String[] UNAUTHENTICATED_PATHS = {
            "/api/users/register",
            "/api/auth/login"
    };

    public AuthenticationFilter(AuthService authService,
                                UserRepository userRepository) {
        System.out.println("Authentication Filter Started.");
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest =
                (HttpServletRequest) request;
        HttpServletResponse httpResponse =
                (HttpServletResponse) response;

        try {

            // ALWAYS SET CORS HEADERS
            setCORSHeaders(httpRequest, httpResponse);

            String requestURI = httpRequest.getRequestURI();
            logger.info("Request URI: {}", requestURI);

            // Handle OPTIONS (Preflight)
            if (httpRequest.getMethod()
                    .equalsIgnoreCase("OPTIONS")) {

                httpResponse.setStatus(
                        HttpServletResponse.SC_OK);
                return;
            }

            // Allow register & login without token
            if (Arrays.asList(UNAUTHENTICATED_PATHS)
                    .contains(requestURI)) {
                chain.doFilter(request, response);
                return;
            }

            // Get token from cookies
            String token =
                    getAuthTokenFromCookies(httpRequest);

            if (token == null ||
                    !authService.validateToken(token)) {

                sendErrorResponse(
                        httpResponse,
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Unauthorized: Invalid or missing token"
                );
                return;
            }

            // Extract username
            String username =
                    authService.extractUsername(token);

            Optional<User> userOptional =
                    userRepository.findByUsername(username);

            if (userOptional.isEmpty()) {
                sendErrorResponse(
                        httpResponse,
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Unauthorized: User not found"
                );
                return;
            }

            User authenticatedUser = userOptional.get();
            Role role = authenticatedUser.getRole();

            logger.info("Authenticated User: {}, Role: {}",
                    authenticatedUser.getUsername(),
                    role);

            // Role-based Access
            if (requestURI.startsWith("/admin/")
                    && role != Role.ADMIN) {

                sendErrorResponse(
                        httpResponse,
                        HttpServletResponse.SC_FORBIDDEN,
                        "Forbidden: Admin access required"
                );
                return;
            }

            if (requestURI.startsWith("/api/")
                    && role != Role.CUSTOMER) {

                sendErrorResponse(
                        httpResponse,
                        HttpServletResponse.SC_FORBIDDEN,
                        "Forbidden: Customer access required"
                );
                return;
            }

            // Attach user
            httpRequest.setAttribute(
                    "authenticatedUser",
                    authenticatedUser
            );

            chain.doFilter(request, response);

        } catch (Exception e) {

            logger.error("Error in AuthenticationFilter", e);

            sendErrorResponse(
                    httpResponse,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Internal server error"
            );
        }
    }

    // Dynamic CORS (NO HARDCODED PORT)
    private void setCORSHeaders(HttpServletRequest request,
                                HttpServletResponse response) {

        String origin = request.getHeader("Origin");

        if (origin != null) {
            response.setHeader(
                    "Access-Control-Allow-Origin", origin);
        }

        response.setHeader(
                "Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS");

        response.setHeader(
                "Access-Control-Allow-Headers",
                "Content-Type, Authorization");

        response.setHeader(
                "Access-Control-Allow-Credentials",
                "true");
    }

    private void sendErrorResponse(
            HttpServletResponse response,
            int statusCode,
            String message) throws IOException {

        response.setStatus(statusCode);
        response.getWriter().write(message);
    }

    private String getAuthTokenFromCookies(
            HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            return Arrays.stream(cookies)
                    .filter(cookie ->
                            "authToken"
                                    .equals(cookie.getName()))
                    .map(Cookie::getValue)
                    .findFirst()
                    .orElse(null);
        }

        return null;
    }
}