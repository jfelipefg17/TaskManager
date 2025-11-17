package team22.project.Repository;

import team22.project.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Spring Data JPA repository for the User entity.
 *
 * - Extends JpaRepository<User, Long>, which automatically provides
 *   standard CRUD operations (save, findById, findAll, delete, etc.)
 *   without requiring boilerplate code.
 * - Defines custom finder methods based on Spring Data JPA's method naming conventions.
 *
 * Connections:
 * - Used in UserService to interact with the database layer.
 * - Integrated with Spring Security to load user details during authentication.
 * - Works closely with RoleRepository (since users are linked to roles).
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by username.
     * - Returns Optional<User> to avoid null handling.
     * - Used in authentication logic (Spring Security will look up the user by username).
     */
    Optional<User> findByUsername(String username);

    /**
     * Checks if a username already exists.
     * - Useful for validating uniqueness before registration.
     */
    Boolean existsByUsername(String username);

    /**
     * Checks if an email already exists.
     * - Useful for validating uniqueness before registration.
     */
    Boolean existsByEmail(String email);
}
