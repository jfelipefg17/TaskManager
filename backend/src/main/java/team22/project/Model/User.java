package team22.project.Model;

import jakarta.persistence.*;
import jakarta.persistence.Entity;

import java.util.HashSet;
import java.util.Set;

/**
 * JPA Entity that represents the "users" table in the database.
 *
 * - Stores basic user information such as username, email, and password.
 * - Each user can have one or more roles, represented through a Many-to-Many relationship.
 * - Used by Spring Security for authentication (username/password)
 *   and authorization (roles/permissions).
 */
@Entity
@Table(name = "users",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "username"),
                @UniqueConstraint(columnNames = "email")
        })
public class User {

    /**
     * Primary key (auto-increment).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Username chosen by the user.
     * - Unique and required (cannot be null).
     * - Limited to 50 characters.
     * - Used as the main identifier in login.
     */
    @Column(nullable = false, length = 50)
    private String username;

    /**
     * Encrypted (hashed) password.
     * - Required (cannot be null).
     * - Will be validated by Spring Security during authentication.
     */
    @Column(nullable = false)
    private String password;

    /**
     * Email address of the user.
     * - Unique and required (cannot be null).
     * - Limited to 100 characters.
     */
    @Column(nullable = false, length = 100)
    private String email;

    /**
     * Roles assigned to the user.
     * - Many-to-Many relationship:
     *   A user can have multiple roles, and a role can belong to multiple users.
     * - FetchType.LAZY: roles are loaded only when explicitly accessed (better performance).
     * - Mapped via "user_roles" join table, linking user_id to role_id.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),           // FK referencing this entity
            inverseJoinColumns = @JoinColumn(name = "role_id"))    // FK referencing Role entity
    private Set<Role> roles = new HashSet<>();

    // ----------------- Constructors -----------------

    // Default constructor (required by JPA)
    public User() {}

    // Convenience constructor for quick initialization
    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }

    // ----------------- Getters and Setters -----------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }

    // ----------------- Utility Methods -----------------

    /**
     * Returns a string representation of the user.
     * ⚠️ Be careful: printing the password here may expose sensitive information.
     * Usually, passwords should be omitted from toString().
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                // Avoid exposing password in logs
                ", email='" + email + '\'' +
                ", roles=" + roles +
                '}';
    }
}
