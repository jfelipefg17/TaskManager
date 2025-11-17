package team22.project.Model;

import jakarta.persistence.*;
import jakarta.persistence.Entity;

/**
 * JPA Entity that represents the "roles" table in the database.
 *
 * - This entity is part of the authentication/authorization system.
 * - Each role defines a specific permission level (USER, MODERATOR, ADMIN).
 * - Roles are typically assigned to a User entity (via a many-to-many or many-to-one relationship).
 * - Spring Security uses roles to restrict access to secured endpoints.
 */
@Entity
@Table(name = "roles")
public class Role {

    /**
     * Primary key (auto-increment).
     * - Uses GenerationType.IDENTITY because roles usually have a small, fixed set of values.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Name of the role.
     * - Stored as a String in the DB (e.g., "ROLE_USER", "ROLE_ADMIN").
     * - Enum mapping ensures type safety in code.
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ERole name;

    /**
     * Enum listing available role types.
     * - Keeps role values centralized and avoids magic strings across the project.
     * - Typically, these roles will be checked in @PreAuthorize annotations or SecurityConfig.
     */
    public enum ERole {
        ROLE_USER,
        ROLE_MODERATOR,
        ROLE_ADMIN
    }

    // Default constructor required by JPA
    public Role() {}

    // Convenience constructor to create roles directly from the enum
    public Role(ERole name) {
        this.name = name;
    }

    // Standard getters and setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public ERole getName() { return name; }
    public void setName(ERole name) { this.name = name; }
}
