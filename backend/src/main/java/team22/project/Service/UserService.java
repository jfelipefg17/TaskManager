package team22.project.Service;


import org.springframework.beans.factory.annotation.Autowired; // For Dependency Injection
import org.springframework.security.crypto.password.PasswordEncoder; // Interface for encoding passwords (CRUCIAL for security)
import org.springframework.stereotype.Service; // Marks this class as a Spring Service component
import org.springframework.transaction.annotation.Transactional; // Annotation for transaction management

import team22.project.DTO.UserRegistrationDto; // Data Transfer Object for incoming registration data
import team22.project.Model.Role; // Custom Role entity
import team22.project.Model.User; // Custom User entity
import team22.project.Repository.RoleRepository; // Data Access Object for Role entities
import team22.project.Repository.UserRepository; // Data Access Object for User entities


import java.util.*; // For Collections (Set, Optional, Collections utility)

/**
 * Main Component: UserService
 *
 * This service class encapsulates the business logic for managing users,
 * such as registration and retrieval. It is part of the 'Service' layer.
 *
 * It is marked with @Service, making it a Spring-managed singleton bean.
 */
@Service
public class UserService {

    // Dependencies (Repositories for data access and Security tool for password handling)
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor for Dependency Injection (Spring's preferred method)
     *
     * CONNECTION: This ensures the UserService is wired up with the necessary
     * components: the data access layer (Repositories) and the security utility (PasswordEncoder).
     */
    @Autowired
    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Business Logic Method: registerNewUser
     *
     * Handles the complete process of creating and persisting a new user account.
     *
     * @param registrationDto The DTO containing the user's input (username, email, raw password).
     * @return The newly created and saved User entity.
     * @throws IllegalStateException If the username or email is already in use.
     *
     * CONNECTION: The @Transactional annotation ensures that the database operation (saving the user)
     * is executed atomically. If any exception (like the RuntimeException) is thrown, the transaction
     * will be rolled back.
     */
    @Transactional
    public User registerNewUser(UserRegistrationDto registrationDto) throws IllegalStateException {
        // 1. Existence Validation (Business Rule Check)
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new IllegalStateException("The username is already taken.");
        }
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new IllegalStateException("The email is already in use.");
        }

        // 2. Create User Object and Encode Password (CRUCIAL Security Step)
        // Never store raw passwords! The PasswordEncoder hashes the plaintext password.
        User user = new User(
                registrationDto.getUsername(),
                registrationDto.getEmail(),
                passwordEncoder.encode(registrationDto.getPassword())
        );

        // 3. Assign Default Role (ROLE_USER)
        // Fetches the 'ROLE_USER' entity from the database using the RoleRepository.
        Optional<Role> userRoleOpt = roleRepository.findByName(Role.ERole.ROLE_USER);

        if (userRoleOpt.isEmpty()) {
            // Failsafe: If the default role isn't configured in the database, stop registration.
            throw new RuntimeException("Error: Default role not found. Please seed the database.");
        }

        // Sets the role collection for the new User. Uses Collections.singletonList() for efficiency.
        user.setRoles(new HashSet<>(Collections.singletonList(userRoleOpt.get())));

        // 4. Persistence
        // Saves the new User entity (with the hashed password and default role) to the database.
        return userRepository.save(user);
    }

    /**
     * Utility Method: findByUsername
     *
     * Simple method to retrieve a User entity by username.
     * CONNECTION: This method is likely called by the CustomUserDetailsService
     * (the one handling authentication) to load the UserDetails.
     *
     * @param username The username to search for.
     * @return An Optional containing the User if found, or empty otherwise.
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}