package team22.project.DTO;

import team22.project.Model.Team;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Team entity.
 * Used for API communication to control data exposure.
 */
public class TeamDTO {
    
    private Long id;
    private String name;
    private String displayName;
    private String description;
    private String visibility;
    private String status;
    private Integer memberCount;
    private Integer maxMembers;
    private String createdByUserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer totalTasks;
    private Integer completedTasks;

    // Default constructor
    public TeamDTO() {}

    // Constructor from entity
    public TeamDTO(Team team) {
        this.id = team.getId();
        this.name = team.getName();
        this.displayName = team.getDisplayName();
        this.description = team.getDescription();
        this.visibility = team.getVisibility() != null ? team.getVisibility().name() : null;
        this.status = team.getStatus() != null ? team.getStatus().name() : null;
        this.memberCount = team.getMemberCount();
        this.maxMembers = team.getMaxMembers();
        this.createdByUserId = team.getCreatedByUserId();
        this.createdAt = team.getCreatedAt();
        this.updatedAt = team.getUpdatedAt();
        this.totalTasks = team.getTotalTasks() != null ? team.getTotalTasks().intValue() : null;
        this.completedTasks = team.getCompletedTasks() != null ? team.getCompletedTasks().intValue() : null;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getMemberCount() { return memberCount; }
    public void setMemberCount(Integer memberCount) { this.memberCount = memberCount; }

    public Integer getMaxMembers() { return maxMembers; }
    public void setMaxMembers(Integer maxMembers) { this.maxMembers = maxMembers; }

    public String getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(String createdByUserId) { this.createdByUserId = createdByUserId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Integer getTotalTasks() { return totalTasks; }
    public void setTotalTasks(Integer totalTasks) { this.totalTasks = totalTasks; }

    public Integer getCompletedTasks() { return completedTasks; }
    public void setCompletedTasks(Integer completedTasks) { this.completedTasks = completedTasks; }
}