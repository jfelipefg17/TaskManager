package team22.project.DTO;

import team22.project.Model.TeamMembership;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for TeamMembership entity.
 * Used for API communication to control data exposure.
 */
public class TeamMembershipDTO {
    
    private Long id;
    private Long teamId;
    private String teamName;
    private Long userId;
    private String userName;
    private String role;
    private String status;
    private LocalDateTime joinedAt;
    private LocalDateTime invitedAt;
    private String invitedByUserId;
    private LocalDateTime acceptedAt;
    private LocalDateTime updatedAt;
    private String notes;
    
    // Permission flags
    private boolean canInvite;
    private boolean canManageTeam;
    private boolean canCreateTasks;
    private boolean canAssignTasks;
    private boolean canViewAllTasks;

    // Default constructor
    public TeamMembershipDTO() {}

    // Constructor from entity
    public TeamMembershipDTO(TeamMembership membership) {
        this.id = membership.getId();
        this.teamId = membership.getTeam().getId();
        this.teamName = membership.getTeam().getDisplayName();
        this.userId = membership.getUser().getId();
        this.userName = membership.getUser().getUsername();
        this.role = membership.getRole() != null ? membership.getRole().name() : null;
        this.status = membership.getStatus() != null ? membership.getStatus().name() : null;
        this.joinedAt = membership.getJoinedAt();
        this.invitedAt = membership.getInvitedAt();
        this.invitedByUserId = membership.getInvitedByUserId();
        this.acceptedAt = membership.getAcceptedAt();
        this.updatedAt = membership.getUpdatedAt();
        this.notes = membership.getNotes();
        this.canInvite = membership.isCanInvite();
        this.canManageTeam = membership.isCanManageTeam();
        this.canCreateTasks = membership.isCanCreateTasks();
        this.canAssignTasks = membership.isCanAssignTasks();
        this.canViewAllTasks = membership.isCanViewAllTasks();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTeamId() { return teamId; }
    public void setTeamId(Long teamId) { this.teamId = teamId; }

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }

    public LocalDateTime getInvitedAt() { return invitedAt; }
    public void setInvitedAt(LocalDateTime invitedAt) { this.invitedAt = invitedAt; }

    public String getInvitedByUserId() { return invitedByUserId; }
    public void setInvitedByUserId(String invitedByUserId) { this.invitedByUserId = invitedByUserId; }

    public LocalDateTime getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(LocalDateTime acceptedAt) { this.acceptedAt = acceptedAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isCanInvite() { return canInvite; }
    public void setCanInvite(boolean canInvite) { this.canInvite = canInvite; }

    public boolean isCanManageTeam() { return canManageTeam; }
    public void setCanManageTeam(boolean canManageTeam) { this.canManageTeam = canManageTeam; }

    public boolean isCanCreateTasks() { return canCreateTasks; }
    public void setCanCreateTasks(boolean canCreateTasks) { this.canCreateTasks = canCreateTasks; }

    public boolean isCanAssignTasks() { return canAssignTasks; }
    public void setCanAssignTasks(boolean canAssignTasks) { this.canAssignTasks = canAssignTasks; }

    public boolean isCanViewAllTasks() { return canViewAllTasks; }
    public void setCanViewAllTasks(boolean canViewAllTasks) { this.canViewAllTasks = canViewAllTasks; }
}