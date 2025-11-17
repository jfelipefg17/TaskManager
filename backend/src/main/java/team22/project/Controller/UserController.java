package team22.project.Controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import team22.project.DTO.LoginRequestDto;
import team22.project.DTO.UserRegistrationDto;
import team22.project.Model.User;
import team22.project.Service.UserService;
import team22.project.util.JwtUtils;

import java.util.*;

/**
 * REST Controller responsible for handling user registration and authentication (login).
 * This controller acts as the entry point for authentication-related API requests.
 */
@RestController
@RequestMapping("/api/auth")
public class UserController { // Keeping the name as UserController

    // Service layer responsible for user business logic (registration, validations, etc.)
    private final UserService userService;

    // Spring Security's authentication manager, used to validate login credentials
    private final AuthenticationManager authenticationManager;

    // Utility class for generating and validating JWT tokens
    private final JwtUtils jwtUtils;

    /**
     * Constructor-based dependency injection.
     */
    @Autowired
    public UserController(UserService userService,
                          AuthenticationManager authenticationManager,
                          JwtUtils jwtUtils) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }


    /**
     * Endpoint for registering a new user.
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        try {
            User newUser = userService.registerNewUser(registrationDto);

            Map<String, String> response = new HashMap<>();
            response.put("message", "User registered successfully!");
            response.put("username", newUser.getUsername());

            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } catch (IllegalStateException e) {
            // Used if username/email already exists
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            // Catch-all for unexpected errors
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal server error"));
        }
    }

    /**
     * Endpoint for authenticating an existing user.
     * * IMPORTANT CHANGE: This method now fetches and includes the user's email
     * and username in the response map for the welcome page display.
     */
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequestDto loginRequest) {
        try {
            // 1. Perform authentication
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // 2. Save authentication in security context
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 3. Generate JWT token
            String jwt = jwtUtils.generateJwtToken(loginRequest.getUsername());

            // 4. Retrieve the full User entity to get the email (KEY CHANGE)
            User user = userService.findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new RuntimeException("Authenticated user not found in database."));


            // 5. Return success response with token, username, and email
            return ResponseEntity.ok(Map.of(
                    "message", "User authenticated successfully!",
                    "token", jwt,
                    "username", user.getUsername(), // Added for welcome page
                    "email", user.getEmail()       // Added for welcome page
            ));

        } catch (Exception e) {
            // Catches exceptions related to bad credentials or authentication failure
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password."));
        }
    }

    /**
     * Example secured endpoint.
     * - Requires a valid JWT token in the Authorization header.
     */
    @GetMapping("/secure-test")
    public ResponseEntity<String> getSecureData() {
        return ResponseEntity.ok("✅ This data is only visible if you send a valid JWT token in the Authorization header.");
    }
}