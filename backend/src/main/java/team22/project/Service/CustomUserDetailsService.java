package team22.project.Service;


import org.springframework.beans.factory.annotation.Autowired; // Dependency Injection
import org.springframework.security.core.GrantedAuthority; // Represents a permission granted to the user
import org.springframework.security.core.authority.SimpleGrantedAuthority; // Basic implementation of GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails; // Core interface containing user info (username, password, authorities)
import org.springframework.security.core.userdetails.UserDetailsService; // Interface to load user details by username
import org.springframework.security.core.userdetails.UsernameNotFoundException; // Exception thrown when a user is not found
import org.springframework.stereotype.Service; // Marks this class as a Spring service component

import team22.project.Model.Role; // Your custom Role entity
import team22.project.Model.User; // Your custom User entity
import team22.project.Repository.UserRepository; // Repository for accessing the User data


import java.util.*; // For Collection, Set, etc.
import java.util.stream.Collectors; // For collecting elements from streams

/**
 * Main Component: CustomUserDetailsService
 *
 * This class implements the core Spring Security interface, UserDetailsService.
 * Its purpose is to load user-specific data during authentication (like a login attempt or JWT validation).
 *
 * CONNECTION: This service acts as the bridge between your application's data layer (UserRepository)
 * and the Spring Security framework.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    // Dependency: UserRepository
    // This is the Data Access Object (DAO) used to query the database for User entities.
    private final UserRepository userRepository;

    /**
     * Constructor for Dependency Injection (Preferred Method)
     *
     * @param userRepository The injected repository. By using constructor injection,
     * the 'userRepository' field is declared as 'final', ensuring
     * it's initialized and immutable.
     */
    @Autowired
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Core Method: loadUserByUsername
     *
     * This method is called by Spring Security's authentication provider whenever
     * an attempt is made to authenticate a user (e.g., during login or when a JWT is processed).
     *
     * @param username The username provided by the client (e.g., from a login form or a JWT).
     * @return A UserDetails object that Spring Security uses to perform password comparison and authorization checks.
     * @throws UsernameNotFoundException Thrown if the user is not found in the database.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. Fetch the User entity from the database using the injected repository.
        // The .orElseThrow() handles the case where the username is not found.
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        // 2. Return a Spring Security UserDetails object.
        // This constructor requires the username, the hashed password (from the database),
        // and a collection of GrantedAuthorities (roles/permissions).
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                mapRolesToAuthorities(user.getRoles()) // Maps your custom Role objects to GrantedAuthority objects
        );
    }

    /**
     * Helper Method: mapRolesToAuthorities
     *
     * Converts the application's internal Role objects (e.g., 'ADMIN', 'USER')
     * into a Collection of GrantedAuthority objects that Spring Security understands.
     *
     * @param roles A collection of custom Role entities associated with the user.
     * @return A collection of GrantedAuthority (SimpleGrantedAuthority) objects.
     */
    private Collection<? extends GrantedAuthority> mapRolesToAuthorities(Collection<Role> roles) {
        // Uses the Stream API for clean, functional mapping.
        return roles.stream()
                // Map each Role object to a SimpleGrantedAuthority, using the role's name.
                // Assuming role.getName() returns an Enum or String that represents the role name (e.g., "ROLE_USER").
                .map(role -> new SimpleGrantedAuthority(role.getName().name()))
                .collect(Collectors.toList());
    }
}