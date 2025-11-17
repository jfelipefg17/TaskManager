package team22.project.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object (DTO) for user registration requests.
 *
 * - This class is used as the input model when a client sends a registration request to the API.
 * - It contains validation annotations from Jakarta Validation (JSR 380),
 *   which Spring Boot automatically applies when the controller receives JSON input
 *   annotated with @Valid.
 * - This prevents invalid data (e.g., empty username, malformed email, short password)
 *   from reaching the service layer.
 *
 * Connections:
 * - Used in UserController.registerUser()
 * - Passed into UserService.registerNewUser() after validation.
 */
public class UserRegistrationDto {

    /**
     * Username chosen by the user.
     * - Must not be blank.
     * - Minimum length: 3 characters, Maximum length: 50 characters.
     * - Validation ensures consistent input before persisting to the database.
     */
    @NotBlank(message = "Username is mandatory")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    /**
     * Email address of the user.
     * - Must not be blank.
     * - Must follow a valid email format (checked by @Email).
     * - Maximum length: 100 characters.
     */
    @NotBlank(message = "Email is mandatory")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must be at most 100 characters")
    private String email;

    /**
     * Raw password chosen by the user.
     * - Must not be blank.
     * - Minimum length: 6 characters, Maximum length: 40 characters.
     * - Typically, this value should never be stored directly.
     *   Instead, it will be hashed (e.g., using BCrypt) before saving to the database.
     */
    @NotBlank(message = "Password is mandatory")
    @Size(min = 6, max = 40, message = "Password must be between 6 and 40 characters")
    private String password;

    // Standard getters and setters (used by Spring and serialization libraries)
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
