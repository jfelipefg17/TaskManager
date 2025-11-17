package team22.project.Model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA Entity representing team membership relationships.
 * Manages the many-to-many relationship between teams and users with additional metadata.
 */
@Entity
@Table(name = "team_memberships",
       uniqueConstraints = @UniqueConstraint(columnNames = {"team_id", "user_id"}))
public class TeamMembership implements Serializable {

    /**
     * Membership roles within a team.
     */
    public enum MembershipRole {
        OWNER,      // Team owner/creator with full permissions
        ADMIN,      // Team administrator with most permissions
        MEMBER,     // Regular team member
        VIEWER      // Read-only access to team
    }

    /**
     * Membership status.
     */
    public enum MembershipStatus {
        ACTIVE,     // Active member
        INVITED,    // Invited but not yet accepted
        SUSPENDED,  // Temporarily suspended
        INACTIVE    // Left or removed from team
    }

    // ========= Primary Fields =========

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The team this membership belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    /**
     * The user who is a member of the team.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Role of the user within the team.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipRole role;

    /**
     * Current status of the membership.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipStatus status;

    // ========= Metadata Fields =========

    /**
     * When the user joined the team.
     */
    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    /**
     * When the membership was last updated.
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * When the user was invited (if applicable).
     */
    @Column(name = "invited_at")
    private LocalDateTime invitedAt;

    /**
     * Who invited this user (user ID).
     */
    @Column(name = "invited_by_user_id", length = 50)
    private String invitedByUserId;

    /**
     * When the invitation was accepted (if applicable).
     */
    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    /**
     * Notes about this membership (optional).
     */
    @Column(length = 1000)
    private String notes;

    // ========= Permission Fields =========

    /**
     * Whether this member can invite others to the team.
     */
    @Column(name = "can_invite", nullable = false)
    private boolean canInvite = false;

    /**
     * Whether this member can manage team settings.
     */
    @Column(name = "can_manage_team", nullable = false)
    private boolean canManageTeam = false;

    /**
     * Whether this member can create tasks for the team.
     */
    @Column(name = "can_create_tasks", nullable = false)
    private boolean canCreateTasks = true;

    /**
     * Whether this member can assign tasks to others.
     */
    @Column(name = "can_assign_tasks", nullable = false)
    private boolean canAssignTasks = false;

    /**
     * Whether this member can view all team tasks.
     */
    @Column(name = "can_view_all_tasks", nullable = false)
    private boolean canViewAllTasks = true;

    // ========= Constructors =========

    /**
     * Default constructor for JPA.
     */
    public TeamMembership() {
        this.role = MembershipRole.MEMBER;
        this.status = MembershipStatus.INVITED;
        this.joinedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Constructor for creating a new membership.
     */
    public TeamMembership(Team team, User user, MembershipRole role, String invitedByUserId) {
        this();
        this.team = team;
        this.user = user;
        this.role = role;
        this.invitedByUserId = invitedByUserId;
        this.invitedAt = LocalDateTime.now();
        setPermissionsBasedOnRole();
    }

    // ========= JPA Lifecycle Callbacks =========

    @PrePersist
    protected void onCreate() {
        if (joinedAt == null) {
            joinedAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = joinedAt;
        }
        if (role == null) {
            role = MembershipRole.MEMBER;
        }
        if (status == null) {
            status = MembershipStatus.INVITED;
        }
        setPermissionsBasedOnRole();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ========= Static Factory Methods =========

    /**
     * Creates a new team membership for an owner.
     */
    public static TeamMembership createOwner(Team team, User user) {
        TeamMembership membership = new TeamMembership(team, user, MembershipRole.OWNER, user.getId().toString());
        membership.status = MembershipStatus.ACTIVE;
        membership.acceptedAt = LocalDateTime.now();
        return membership;
    }

    /**
     * Creates a new invitation to join a team.
     */
    public static TeamMembership createInvitation(Team team, User user, MembershipRole role, String invitedByUserId) {
        return new TeamMembership(team, user, role, invitedByUserId);
    }

    /**
     * Creates a direct membership (no invitation required).
     */
    public static TeamMembership createDirectMembership(Team team, User user, MembershipRole role, String addedByUserId) {
        TeamMembership membership = new TeamMembership(team, user, role, addedByUserId);
        membership.status = MembershipStatus.ACTIVE;
        membership.acceptedAt = LocalDateTime.now();
        return membership;
    }

    // ========= Business Logic Methods =========

    /**
     * Accepts an invitation to join the team.
     */
    public void acceptInvitation() {
        if (status != MembershipStatus.INVITED) {
            throw new IllegalStateException("Can only accept invitations, current status: " + status);
        }
        this.status = MembershipStatus.ACTIVE;
        this.acceptedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Suspends this membership.
     */
    public void suspend(String reason) {
        if (status == MembershipStatus.INACTIVE) {
            throw new IllegalStateException("Cannot suspend inactive membership");
        }
        this.status = MembershipStatus.SUSPENDED;
        this.notes = (notes != null ? notes + "; " : "") + "Suspended: " + reason;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Reactivates a suspended membership.
     */
    public void reactivate() {
        if (status != MembershipStatus.SUSPENDED) {
            throw new IllegalStateException("Can only reactivate suspended memberships");
        }
        this.status = MembershipStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Removes/deactivates this membership.
     */
    public void remove(String reason) {
        this.status = MembershipStatus.INACTIVE;
        this.notes = (notes != null ? notes + "; " : "") + "Removed: " + reason;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Changes the role of this membership.
     */
    public void changeRole(MembershipRole newRole, String changedByUserId) {
        if (this.role == newRole) {
            return; // No change needed
        }
        
        // Don't allow changing owner role without explicit transfer
        if (this.role == MembershipRole.OWNER && newRole != MembershipRole.OWNER) {
            throw new IllegalStateException("Cannot change owner role directly, use transferOwnership");
        }
        
        this.role = newRole;
        setPermissionsBasedOnRole();
        this.notes = (notes != null ? notes + "; " : "") + 
                    "Role changed by " + changedByUserId + " at " + LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Transfers ownership to another member (this membership becomes admin).
     */
    public void transferOwnership(TeamMembership newOwner, String transferredByUserId) {
        if (this.role != MembershipRole.OWNER) {
            throw new IllegalStateException("Only owners can transfer ownership");
        }
        if (newOwner.getTeam().getId() != this.team.getId()) {
            throw new IllegalArgumentException("New owner must be in the same team");
        }
        
        // Change this membership to admin
        this.role = MembershipRole.ADMIN;
        setPermissionsBasedOnRole();
        
        // Change target membership to owner
        newOwner.role = MembershipRole.OWNER;
        newOwner.setPermissionsBasedOnRole();
        
        // Update notes
        this.notes = (notes != null ? notes + "; " : "") + 
                    "Ownership transferred to " + newOwner.getUser().getUsername() + 
                    " by " + transferredByUserId + " at " + LocalDateTime.now();
        
        this.updatedAt = LocalDateTime.now();
        newOwner.updatedAt = LocalDateTime.now();
    }

    /**
     * Sets permissions based on the current role.
     */
    public void setPermissionsBasedOnRole() {
        switch (role) {
            case OWNER:
                canInvite = true;
                canManageTeam = true;
                canCreateTasks = true;
                canAssignTasks = true;
                canViewAllTasks = true;
                break;
            case ADMIN:
                canInvite = true;
                canManageTeam = true;
                canCreateTasks = true;
                canAssignTasks = true;
                canViewAllTasks = true;
                break;
            case MEMBER:
                canInvite = false;
                canManageTeam = false;
                canCreateTasks = true;
                canAssignTasks = false;
                canViewAllTasks = true;
                break;
            case VIEWER:
                canInvite = false;
                canManageTeam = false;
                canCreateTasks = false;
                canAssignTasks = false;
                canViewAllTasks = true;
                break;
        }
    }

    /**
     * Checks if this membership is active.
     */
    public boolean isActive() {
        return status == MembershipStatus.ACTIVE;
    }

    /**
     * Checks if this membership is pending invitation.
     */
    public boolean isPending() {
        return status == MembershipStatus.INVITED;
    }

    /**
     * Checks if this membership can perform admin actions.
     */
    public boolean canPerformAdminActions() {
        return isActive() && (role == MembershipRole.OWNER || role == MembershipRole.ADMIN);
    }

    /**
     * Checks if this membership can modify team settings.
     */
    public boolean canModifyTeam() {
        return isActive() && canManageTeam;
    }

    /**
     * Gets a display name for this membership.
     */
    public String getDisplayName() {
        return user.getUsername() + " (" + role + ")";
    }

    // ========= Getters and Setters =========

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public MembershipRole getRole() { return role; }
    public void setRole(MembershipRole role) { 
        this.role = role;
        setPermissionsBasedOnRole();
    }

    public MembershipStatus getStatus() { return status; }
    public void setStatus(MembershipStatus status) { this.status = status; }

    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getInvitedAt() { return invitedAt; }
    public void setInvitedAt(LocalDateTime invitedAt) { this.invitedAt = invitedAt; }

    public String getInvitedByUserId() { return invitedByUserId; }
    public void setInvitedByUserId(String invitedByUserId) { this.invitedByUserId = invitedByUserId; }

    public LocalDateTime getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(LocalDateTime acceptedAt) { this.acceptedAt = acceptedAt; }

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

    // ========= Object Methods =========

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TeamMembership)) return false;
        TeamMembership that = (TeamMembership) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "TeamMembership{" +
                "id=" + id +
                ", team=" + (team != null ? team.getName() : "null") +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", role=" + role +
                ", status=" + status +
                ", joinedAt=" + joinedAt +
                '}';
    }
}