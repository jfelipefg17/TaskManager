package team22.project.DTO;

import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for updating member role.
 */
public class UpdateMemberRoleRequest {
    
    @NotNull(message = "Role is required")
    private String role;

    // Default constructor
    public UpdateMemberRoleRequest() {}

    // Constructor
    public UpdateMemberRoleRequest(String role) {
        this.role = role;
    }

    // Getters and Setters
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}