package team22.project.Model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA Entity that represents the "subtasks" table in the database.
 * Represents a subtask that belongs to a parent task.
 * 
 * This entity provides a way to break down larger tasks into smaller,
 * more manageable pieces while maintaining a hierarchical relationship.
 */
@Entity
@Table(name = "subtasks")
public class Subtask implements Serializable {

    // ========= Enums =========
    
    /**
     * Subtask status representing the current state.
     */
    public enum Status {
        TODO,          // Subtask is created but not started
        IN_PROGRESS,   // Subtask is being worked on
        DONE,          // Subtask is completed
        CANCELED       // Subtask is canceled
    }

    /**
     * Subtask priority level.
     */
    public enum Priority {
        LOW, MEDIUM, HIGH
    }

    // ========= Primary Fields =========
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 1000)
    private String description;

    // ========= Relationship Fields =========
    
    /**
     * Parent task that this subtask belongs to.
     * Many subtasks can belong to one task.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_task_id", nullable = false)
    private Task parentTask;

    // ========= Status & Priority =========
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Priority priority;

    // ========= User Assignment Fields =========
    
    /**
     * User ID who created the subtask.
     */
    @Column(name = "creator_user_id")
    private String creatorUserId;

    /**
     * User ID assigned to complete the subtask.
     */
    @Column(name = "assignee_user_id")
    private String assigneeUserId;

    // ========= Progress & Estimation =========
    
    /**
     * Estimated effort/difficulty for this subtask (1-10 scale).
     */
    private Integer estimatedEffort;

    /**
     * Actual time spent on this subtask (in minutes).
     */
    private Integer actualTimeSpent;

    /**
     * Order/position of this subtask within the parent task.
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

    // ========= Timestamps =========
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // ========= Constructors =========
    
    /**
     * Default constructor required by JPA.
     */
    public Subtask() {
        this.status = Status.TODO;
        this.priority = Priority.MEDIUM;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Constructor with required fields.
     */
    public Subtask(String title, Task parentTask, String creatorUserId) {
        this();
        this.title = title;
        this.parentTask = parentTask;
        this.creatorUserId = creatorUserId;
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
        if (status == null) {
            status = Status.TODO;
        }
        if (priority == null) {
            priority = Priority.MEDIUM;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ========= Static Factory Methods =========
    
    /**
     * Creates a new subtask with minimal required fields.
     */
    public static Subtask createNew(String title, Task parentTask, String creatorUserId) {
        Subtask subtask = new Subtask();
        subtask.title = title;
        subtask.parentTask = parentTask;
        subtask.creatorUserId = creatorUserId;
        subtask.assigneeUserId = creatorUserId; // Default to creator
        subtask.status = Status.TODO;
        subtask.priority = Priority.MEDIUM;
        subtask.createdAt = LocalDateTime.now();
        subtask.updatedAt = LocalDateTime.now();
        return subtask;
    }

    // ========= Domain Business Logic Methods =========
    
    /**
     * Starts the subtask (transitions to IN_PROGRESS).
     */
    public void start(String operatorUserId) {
        if (status == Status.DONE || status == Status.CANCELED) {
            throw new IllegalStateException("Cannot start a completed or canceled subtask");
        }
        this.status = Status.IN_PROGRESS;
        touch(operatorUserId);
    }

    /**
     * Marks the subtask as complete.
     */
    public void complete(String operatorUserId) {
        if (status == Status.CANCELED) {
            throw new IllegalStateException("Cannot complete a canceled subtask");
        }
        this.status = Status.DONE;
        this.completedAt = LocalDateTime.now();
        touch(operatorUserId);
    }

    /**
     * Cancels the subtask.
     */
    public void cancel(String operatorUserId) {
        if (status == Status.DONE) {
            throw new IllegalStateException("Cannot cancel a completed subtask");
        }
        this.status = Status.CANCELED;
        touch(operatorUserId);
    }

    /**
     * Reopens a completed or canceled subtask.
     */
    public void reopen(String operatorUserId) {
        if (this.status == Status.DONE || this.status == Status.CANCELED) {
            this.status = Status.TODO;
            this.completedAt = null;
            touch(operatorUserId);
        }
    }

    /**
     * Changes the subtask title.
     */
    public void retitle(String newTitle, String operatorUserId) {
        if (newTitle == null || newTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be blank");
        }
        this.title = newTitle;
        touch(operatorUserId);
    }

    /**
     * Reassigns the subtask to a different user.
     */
    public void reassign(String newAssigneeUserId, String operatorUserId) {
        this.assigneeUserId = newAssigneeUserId;
        touch(operatorUserId);
    }

    /**
     * Changes the subtask priority.
     */
    public void reprioritize(Priority newPriority, String operatorUserId) {
        Objects.requireNonNull(newPriority, "priority");
        this.priority = newPriority;
        touch(operatorUserId);
    }

    /**
     * Updates the estimated effort.
     */
    public void updateEstimatedEffort(Integer effort, String operatorUserId) {
        if (effort != null && (effort < 1 || effort > 10)) {
            throw new IllegalArgumentException("Estimated effort must be between 1 and 10");
        }
        this.estimatedEffort = effort;
        touch(operatorUserId);
    }

    /**
     * Updates the actual time spent on this subtask.
     */
    public void updateActualTimeSpent(Integer timeInMinutes, String operatorUserId) {
        if (timeInMinutes != null && timeInMinutes < 0) {
            throw new IllegalArgumentException("Actual time spent cannot be negative");
        }
        this.actualTimeSpent = timeInMinutes;
        touch(operatorUserId);
    }

    /**
     * Updates the sort order of this subtask.
     */
    public void updateSortOrder(Integer newOrder, String operatorUserId) {
        this.sortOrder = newOrder;
        touch(operatorUserId);
    }

    // ========= Utility Methods =========
    
    /**
     * Checks if the subtask is completed.
     */
    public boolean isCompleted() {
        return status == Status.DONE;
    }

    /**
     * Checks if the subtask is in progress.
     */
    public boolean isInProgress() {
        return status == Status.IN_PROGRESS;
    }

    /**
     * Checks if the subtask is canceled.
     */
    public boolean isCanceled() {
        return status == Status.CANCELED;
    }

    /**
     * Gets the progress percentage (0-100) based on status.
     */
    public int getProgressPercentage() {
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

    // ========= Internal Helper Methods =========
    
    private void touch(String operatorUserId) {
        this.updatedAt = LocalDateTime.now();
        // Note: In a more sophisticated system, you might want to track who made the change
    }

    // ========= Getters & Setters =========
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Task getParentTask() { return parentTask; }
    public void setParentTask(Task parentTask) { this.parentTask = parentTask; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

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

    // ========= Object Methods =========
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Subtask)) return false;
        Subtask subtask = (Subtask) o;
        return Objects.equals(id, subtask.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Subtask{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", priority=" + priority +
                ", assigneeUserId='" + assigneeUserId + '\'' +
                ", parentTaskId=" + (parentTask != null ? parentTask.getId() : null) +
                ", estimatedEffort=" + estimatedEffort +
                ", actualTimeSpent=" + actualTimeSpent +
                ", sortOrder=" + sortOrder +
                '}';
    }
}