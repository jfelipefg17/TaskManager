package team22.project.DTO;

import team22.project.Model.Subtask;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Subtask entities.
 * Used to transfer subtask data between frontend and backend.
 */
public class SubtaskDto {
    
    private Long id;
    private String title;
    private String description;
    private Long parentTaskId;
    private Subtask.Status status;
    private Subtask.Priority priority;
    private String creatorUserId;
    private String assigneeUserId;
    private Integer estimatedEffort;
    private Integer actualTimeSpent;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;

    // Default constructor
    public SubtaskDto() {}

    // Constructor with all fields
    public SubtaskDto(Long id, String title, String description, Long parentTaskId,
                      Subtask.Status status, Subtask.Priority priority,
                      String creatorUserId, String assigneeUserId,
                      Integer estimatedEffort, Integer actualTimeSpent, Integer sortOrder,
                      LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime completedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.parentTaskId = parentTaskId;
        this.status = status;
        this.priority = priority;
        this.creatorUserId = creatorUserId;
        this.assigneeUserId = assigneeUserId;
        this.estimatedEffort = estimatedEffort;
        this.actualTimeSpent = actualTimeSpent;
        this.sortOrder = sortOrder;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.completedAt = completedAt;
    }

    // Static factory method to create DTO from Entity
    public static SubtaskDto fromEntity(Subtask subtask) {
        if (subtask == null) return null;
        
        return new SubtaskDto(
            subtask.getId(),
            subtask.getTitle(),
            subtask.getDescription(),
            subtask.getParentTask() != null ? subtask.getParentTask().getId() : null,
            subtask.getStatus(),
            subtask.getPriority(),
            subtask.getCreatorUserId(),
            subtask.getAssigneeUserId(),
            subtask.getEstimatedEffort(),
            subtask.getActualTimeSpent(),
            subtask.getSortOrder(),
            subtask.getCreatedAt(),
            subtask.getUpdatedAt(),
            subtask.getCompletedAt()
        );
    }

    // Method to convert DTO to Entity (for updates)
    public Subtask toEntity() {
        Subtask subtask = new Subtask();
        subtask.setId(this.id);
        subtask.setTitle(this.title);
        subtask.setDescription(this.description);
        subtask.setStatus(this.status);
        subtask.setPriority(this.priority);
        subtask.setCreatorUserId(this.creatorUserId);
        subtask.setAssigneeUserId(this.assigneeUserId);
        subtask.setEstimatedEffort(this.estimatedEffort);
        subtask.setActualTimeSpent(this.actualTimeSpent);
        subtask.setSortOrder(this.sortOrder);
        subtask.setCreatedAt(this.createdAt);
        subtask.setUpdatedAt(this.updatedAt);
        subtask.setCompletedAt(this.completedAt);
        return subtask;
    }

    // Utility methods
    public boolean isCompleted() {
        return status == Subtask.Status.DONE;
    }

    public boolean isInProgress() {
        return status == Subtask.Status.IN_PROGRESS;
    }

    public int getProgressPercentage() {
        if (status == null) return 0;
        switch (status) {
            case TODO:
                return 0;
            case IN_PROGRESS:
                return 50;
            case DONE:
                return 100;
            case CANCELED:
                return 0;
            default:
                return 0;
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getParentTaskId() { return parentTaskId; }
    public void setParentTaskId(Long parentTaskId) { this.parentTaskId = parentTaskId; }

    public Subtask.Status getStatus() { return status; }
    public void setStatus(Subtask.Status status) { this.status = status; }

    public Subtask.Priority getPriority() { return priority; }
    public void setPriority(Subtask.Priority priority) { this.priority = priority; }

    public String getCreatorUserId() { return creatorUserId; }
    public void setCreatorUserId(String creatorUserId) { this.creatorUserId = creatorUserId; }

    public String getAssigneeUserId() { return assigneeUserId; }
    public void setAssigneeUserId(String assigneeUserId) { this.assigneeUserId = assigneeUserId; }

    public Integer getEstimatedEffort() { return estimatedEffort; }
    public void setEstimatedEffort(Integer estimatedEffort) { this.estimatedEffort = estimatedEffort; }

    public Integer getActualTimeSpent() { return actualTimeSpent; }
    public void setActualTimeSpent(Integer actualTimeSpent) { this.actualTimeSpent = actualTimeSpent; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    @Override
    public String toString() {
        return "SubtaskDto{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", priority=" + priority +
                ", parentTaskId=" + parentTaskId +
                ", assigneeUserId='" + assigneeUserId + '\'' +
                ", estimatedEffort=" + estimatedEffort +
                ", sortOrder=" + sortOrder +
                '}';
    }
}