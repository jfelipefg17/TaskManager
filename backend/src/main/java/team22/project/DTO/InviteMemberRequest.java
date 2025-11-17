package team22.project.DTO;

import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for inviting a user to a team.
 */
public class InviteMemberRequest {
    
    @NotNull(message = "User ID is required")
    private Long userId;
    
    private String role = "MEMBER"; // Default to MEMBER role

    // Default constructor
    public InviteMemberRequest() {}

    // Constructor
    public InviteMemberRequest(Long userId, String role) {
        this.userId = userId;
        this.role = role;
    }

    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}