package team22.project.Model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;

/**
 * JPA Entity representing a team in the task management system.
 * Teams allow users to collaborate on tasks and projects together.
 */
@Entity
@Table(name = "teams")
public class Team implements Serializable {

    /**
     * Team visibility settings.
     */
    public enum Visibility {
        PUBLIC,     // Anyone can see and request to join
        PRIVATE,    // Only members can see, invitation only
        HIDDEN      // Completely hidden, admin only
    }

    /**
     * Team status.
     */
    public enum Status {
        ACTIVE,     // Team is active and operational
        INACTIVE,   // Team is temporarily inactive
        ARCHIVED    // Team is archived (read-only)
    }

    // ========= Primary Fields =========

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique team name.
     */
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /**
     * Human-readable display name.
     */
    @Column(name = "display_name", length = 200)
    private String displayName;

    /**
     * Team description.
     */
    @Column(length = 2000)
    private String description;

    /**
     * Team visibility setting.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Visibility visibility;

    /**
     * Current team status.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    // ========= Metadata Fields =========

    /**
     * When the team was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * When the team was last updated.
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * User ID who created the team.
     */
    @Column(name = "created_by_user_id", nullable = false, length = 50)
    private String createdByUserId;

    // ========= Configuration Fields =========

    /**
     * Team avatar/logo URL.
     */
    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    /**
     * Team color theme (hex color).
     */
    @Column(length = 7)
    private String color;

    /**
     * Team website or external link.
     */
    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    /**
     * Team location or timezone.
     */
    @Column(length = 100)
    private String location;

    /**
     * Whether to allow external task assignments.
     */
    @Column(name = "allow_external_assignments", nullable = false)
    private boolean allowExternalAssignments = false;

    /**
     * Whether to require approval for new members.
     */
    @Column(name = "require_approval", nullable = false)
    private boolean requireApproval = true;

    /**
     * Maximum number of team members (0 = unlimited).
     */
    @Column(name = "max_members")
    private Integer maxMembers = 0;

    // ========= Statistics Fields =========

    /**
     * Total number of tasks created by this team.
     */
    @Column(name = "total_tasks", nullable = false)
    private Long totalTasks = 0L;

    /**
     * Total number of completed tasks.
     */
    @Column(name = "completed_tasks", nullable = false)
    private Long completedTasks = 0L;

    /**
     * Current number of active members.
     */
    @Column(name = "member_count", nullable = false)
    private Integer memberCount = 0;

    // ========= Relationships =========

    /**
     * Team memberships (users in this team).
     * One team can have many memberships.
     */
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<TeamMembership> memberships = new ArrayList<>();

    /**
     * Tasks created for this team.
     * One team can have many tasks.
     */
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Task> tasks = new ArrayList<>();

    // ========= Constructors =========

    /**
     * Default constructor for JPA.
     */
    public Team() {
        this.visibility = Visibility.PRIVATE;
        this.status = Status.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Constructor for creating a new team.
     */
    public Team(String name, String description, String createdByUserId) {
        this();
        this.name = name;
        this.displayName = name; // Default display name to name
        this.description = description;
        this.createdByUserId = createdByUserId;
    }

    // ========= JPA Lifecycle Callbacks =========

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = createdAt;
        }
        if (visibility == null) {
            visibility = Visibility.PRIVATE;
        }
        if (status == null) {
            status = Status.ACTIVE;
        }
        if (displayName == null || displayName.trim().isEmpty()) {
            displayName = name;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ========= Static Factory Methods =========

    /**
     * Creates a new team with the creator as owner.
     */
    public static Team create(String name, String description, String createdByUserId) {
        return new Team(name, description, createdByUserId);
    }

    /**
     * Creates a public team.
     */
    public static Team createPublic(String name, String description, String createdByUserId) {
        Team team = new Team(name, description, createdByUserId);
        team.visibility = Visibility.PUBLIC;
        team.requireApproval = false;
        return team;
    }

    // ========= Business Logic Methods =========

    /**
     * Adds a new member to the team.
     */
    public TeamMembership addMember(User user, TeamMembership.MembershipRole role, String addedByUserId) {
        if (isAtMaxCapacity()) {
            throw new IllegalStateException("Team is at maximum capacity");
        }
        
        // Check if user is already a member
        if (hasMember(user)) {
            throw new IllegalArgumentException("User is already a member of this team");
        }

        TeamMembership membership = TeamMembership.createDirectMembership(this, user, role, addedByUserId);
        memberships.add(membership);
        memberCount++;
        updatedAt = LocalDateTime.now();
        
        return membership;
    }

    /**
     * Invites a user to join the team.
     */
    public TeamMembership inviteMember(User user, TeamMembership.MembershipRole role, String invitedByUserId) {
        if (isAtMaxCapacity()) {
            throw new IllegalStateException("Team is at maximum capacity");
        }
        
        // Check if user is already a member or has pending invitation
        if (hasMemberOrInvitation(user)) {
            throw new IllegalArgumentException("User is already a member or has a pending invitation");
        }

        TeamMembership membership = TeamMembership.createInvitation(this, user, role, invitedByUserId);
        memberships.add(membership);
        updatedAt = LocalDateTime.now();
        
        return membership;
    }

    /**
     * Removes a member from the team.
     */
    public void removeMember(User user, String removedByUserId, String reason) {
        TeamMembership membership = findMembershipByUser(user);
        if (membership == null) {
            throw new IllegalArgumentException("User is not a member of this team");
        }
        
        // Don't allow removing the last owner
        if (membership.getRole() == TeamMembership.MembershipRole.OWNER && getOwnerCount() <= 1) {
            throw new IllegalStateException("Cannot remove the last owner of the team");
        }
        
        membership.remove(reason);
        if (membership.isActive()) {
            memberCount--;
        }
        updatedAt = LocalDateTime.now();
    }

    /**
     * Changes the visibility of the team.
     */
    public void changeVisibility(Visibility newVisibility, String changedByUserId) {
        this.visibility = newVisibility;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Archives the team (makes it read-only).
     */
    public void archive(String archivedByUserId) {
        this.status = Status.ARCHIVED;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Reactivates an archived team.
     */
    public void reactivate(String reactivatedByUserId) {
        if (status == Status.ARCHIVED) {
            this.status = Status.ACTIVE;
            this.updatedAt = LocalDateTime.now();
        }
    }

    /**
     * Updates team statistics (call when tasks are created/completed).
     */
    public void updateTaskStatistics(long totalTasksCount, long completedTasksCount) {
        this.totalTasks = totalTasksCount;
        this.completedTasks = completedTasksCount;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Checks if the team is at maximum capacity.
     */
    public boolean isAtMaxCapacity() {
        return maxMembers != null && maxMembers > 0 && memberCount >= maxMembers;
    }

    /**
     * Checks if a user is a member of this team.
     */
    public boolean hasMember(User user) {
        return memberships.stream()
                .anyMatch(m -> m.getUser().getId().equals(user.getId()) && m.isActive());
    }

    /**
     * Checks if a user is a member or has a pending invitation.
     */
    public boolean hasMemberOrInvitation(User user) {
        return memberships.stream()
                .anyMatch(m -> m.getUser().getId().equals(user.getId()) && 
                          (m.isActive() || m.isPending()));
    }

    /**
     * Finds a membership by user.
     */
    public TeamMembership findMembershipByUser(User user) {
        return memberships.stream()
                .filter(m -> m.getUser().getId().equals(user.getId()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets all active memberships.
     */
    public List<TeamMembership> getActiveMemberships() {
        return memberships.stream()
                .filter(TeamMembership::isActive)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Gets all pending invitations.
     */
    public List<TeamMembership> getPendingInvitations() {
        return memberships.stream()
                .filter(TeamMembership::isPending)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Gets the count of owners in the team.
     */
    public long getOwnerCount() {
        return memberships.stream()
                .filter(m -> m.isActive() && m.getRole() == TeamMembership.MembershipRole.OWNER)
                .count();
    }

    /**
     * Gets all owners of the team.
     */
    public List<TeamMembership> getOwners() {
        return memberships.stream()
                .filter(m -> m.isActive() && m.getRole() == TeamMembership.MembershipRole.OWNER)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Checks if the team is active.
     */
    public boolean isActive() {
        return status == Status.ACTIVE;
    }

    /**
     * Checks if the team is archived.
     */
    public boolean isArchived() {
        return status == Status.ARCHIVED;
    }

    /**
     * Checks if the team is publicly visible.
     */
    public boolean isPublic() {
        return visibility == Visibility.PUBLIC;
    }

    /**
     * Gets the completion percentage for team tasks.
     */
    public double getCompletionPercentage() {
        if (totalTasks == 0) return 0.0;
        return (double) completedTasks / totalTasks * 100.0;
    }

    /**
     * Gets a display string for the team.
     */
    public String getDisplayString() {
        return displayName != null ? displayName : name;
    }

    // ========= Getters and Setters =========

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Visibility getVisibility() { return visibility; }
    public void setVisibility(Visibility visibility) { this.visibility = visibility; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(String createdByUserId) { this.createdByUserId = createdByUserId; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getWebsiteUrl() { return websiteUrl; }
    public void setWebsiteUrl(String websiteUrl) { this.websiteUrl = websiteUrl; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public boolean isAllowExternalAssignments() { return allowExternalAssignments; }
    public void setAllowExternalAssignments(boolean allowExternalAssignments) { 
        this.allowExternalAssignments = allowExternalAssignments; 
    }

    public boolean isRequireApproval() { return requireApproval; }
    public void setRequireApproval(boolean requireApproval) { this.requireApproval = requireApproval; }

    public Integer getMaxMembers() { return maxMembers; }
    public void setMaxMembers(Integer maxMembers) { this.maxMembers = maxMembers; }

    public Long getTotalTasks() { return totalTasks; }
    public void setTotalTasks(Long totalTasks) { this.totalTasks = totalTasks; }

    public Long getCompletedTasks() { return completedTasks; }
    public void setCompletedTasks(Long completedTasks) { this.completedTasks = completedTasks; }

    public Integer getMemberCount() { return memberCount; }
    public void setMemberCount(Integer memberCount) { this.memberCount = memberCount; }

    public List<TeamMembership> getMemberships() { 
        return memberships != null ? Collections.unmodifiableList(memberships) : Collections.emptyList(); 
    }
    public void setMemberships(List<TeamMembership> memberships) { this.memberships = memberships; }

    public List<Task> getTasks() { 
        return tasks != null ? Collections.unmodifiableList(tasks) : Collections.emptyList(); 
    }
    public void setTasks(List<Task> tasks) { this.tasks = tasks; }

    // ========= Object Methods =========

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Team)) return false;
        Team team = (Team) o;
        return Objects.equals(id, team.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Team{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", displayName='" + displayName + '\'' +
                ", visibility=" + visibility +
                ", status=" + status +
                ", memberCount=" + memberCount +
                ", totalTasks=" + totalTasks +
                ", completedTasks=" + completedTasks +
                '}';
    }
}