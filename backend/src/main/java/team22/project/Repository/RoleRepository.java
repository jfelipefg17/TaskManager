package team22.project.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import team22.project.Model.Role;

import java.util.Optional;

/**
 * Spring Data JPA repository for the Role entity.
 *
 * - Extends JpaRepository<Role, Integer>, which provides built-in CRUD operations
 *   (save, findById, findAll, delete, etc.) without needing to write boilerplate code.
 * - This repository is responsible for querying the "roles" table in the database.
 * - Spring automatically generates the implementation at runtime.
 *
 * Connections:
 * - Used in services (e.g., UserService) when assigning roles to users during registration.
 * - Works together with Role entity and User entity (through the many-to-many relationship).
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {

    /**
     * Custom finder method that retrieves a Role by its enum name.
     * - Spring Data JPA automatically builds the query based on the method name.
     * - Example: roleRepository.findByName(Role.ERole.ROLE_ADMIN)
     *   will look up the "roles" table for the entry with name = 'ROLE_ADMIN'.
     */
    Optional<Role> findByName(Role.ERole name);
}
