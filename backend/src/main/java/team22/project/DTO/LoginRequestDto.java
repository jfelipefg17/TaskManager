package team22.project.DTO;

import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object (DTO) for user authentication (login) requests.
 *
 * - This class is used as the input model when a client tries to log in.
 * - It is mapped from the JSON body of the login request (in UserController.authenticateUser()).
 * - Contains validation annotations from Jakarta Validation (JSR 380),
 *   which ensure that empty credentials cannot be submitted.
 *
 * Connections:
 * - Used in UserController.authenticateUser()
 * - Passed into AuthenticationManager (via UsernamePasswordAuthenticationToken)
 *   to validate credentials against UserDetailsService.
 */
public class LoginRequestDto {

    /**
     * Username provided by the user during login.
     * - Cannot be blank.
     * - If missing or empty, Spring will automatically reject the request
     *   with a 400 Bad Request error before reaching the controller logic.
     */
    @NotBlank(message = "Username is mandatory")
    private String username;

    /**
     * Password provided by the user during login.
     * - Cannot be blank.
     * - This value is never stored directly in the database in plain text.
     *   It is only passed to the authentication manager for verification.
     */
    @NotBlank(message = "Password is mandatory")
    private String password;

    // Standard getters and setters (used by Spring when binding JSON input).
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
