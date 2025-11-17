package team22.project.Model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * Unified JPA Entity that represents the "tasks" table in the database.
 * Combines gamification features (difficulty, exp, entityy) with rich task management
 * capabilities (status tracking, priority, assignments, tags, change history).
 * 
 * This entity serves as both the persistence layer (JPA) and domain model with
 * business logic for task lifecycle management.
 */
@Entity
@Table(name = "tasks")
public class Task implements Serializable {

    // ========= Enums =========
    
    /**
     * Task status representing the current state in the workflow.
     */
    public enum Status {
        OPEN,          // Task is created but not started
        IN_PROGRESS,   // Task is being worked on
        BLOCKED,       // Task is blocked by external factors
        DONE,          // Task is completed
        CANCELED       // Task is canceled
    }

    /**
     * Task priority level.
     */
    public enum Priority {
        LOW, MEDIUM, HIGH, URGENT
    }

    // ========= Primary Fields =========
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    // ========= Gamification Fields =========
    
    /**
     * Associated game entity (character) that owns this task.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entityy_id")
    private Entityy entityy;

    /**
     * Team this task belongs to (optional for team collaboration).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    /**
     * Legacy "done" field - kept for backward compatibility.
     * Use status == DONE for new code.
     */
    private boolean done;

    /**
     * Task difficulty level (1-10 scale typically).
     */
    private Integer difficulty;

    /**
     * Experience points awarded upon task completion.
     */
    private Integer exp;

    // ========= User Assignment Fields =========
    
    /**
     * User ID who created the task.
     */
    @Column(name = "creator_user_id")
    private String creatorUserId;

    /**
     * User ID assigned to complete the task.
     */
    @Column(name = "assignee_user_id")
    private String assigneeUserId;

    // ========= Status & Priority =========
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Priority priority;

    // ========= Tags =========
    
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "task_tags", joinColumns = @JoinColumn(name = "task_id"))
    @Column(name = "tag")
    private List<String> tagList = new ArrayList<>();

    // ========= Due Date/Time Fields =========
    
    /**
     * Due date (date only, no time component).
     */
    @Column(name = "due_date")
    private LocalDate dueDate;

    /**
     * Due time (time only, no date component).
     */
    @Column(name = "due_time")
    private LocalTime dueTime;

    /**
     * Complete due date-time combined.
     */
    @Column(name = "due_at")
    private LocalDateTime dueAt;

    // ========= Timestamps =========
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ========= Attachments & Comments =========
    
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "task_attachments", joinColumns = @JoinColumn(name = "task_id"))
    @Column(name = "url", length = 500)
    private List<String> attachmentUrls = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "task_comments", joinColumns = @JoinColumn(name = "task_id"))
    @Column(name = "comment_id")
    private List<String> commentIds = new ArrayList<>();

    // ========= Subtasks =========
    
    /**
     * Subtasks belonging to this task.
     * One task can have many subtasks.
     */
    @OneToMany(mappedBy = "parentTask", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @OrderBy("sortOrder ASC, createdAt ASC")
    private List<Subtask> subtasks = new ArrayList<>();

    // ========= Change History =========
    
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "task_change_history", joinColumns = @JoinColumn(name = "task_id"))
    private List<ChangeRecord> changeHistory = new ArrayList<>();

    // ========= Constructors =========
    
    /**
     * Default constructor required by JPA.
     */
    public Task() {
        this.status = Status.OPEN;
        this.priority = Priority.MEDIUM;
        this.done = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Legacy parameterized constructor for backward compatibility.
     */
    public Task(Long id, Entityy entityy, boolean done, int difficulty, int exp, LocalDate dueDate) {
        this();
        this.id = id;
        this.entityy = entityy;
        this.done = done;
        this.difficulty = difficulty;
        this.exp = exp;
        this.dueDate = dueDate;
        this.status = done ? Status.DONE : Status.OPEN;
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
            status = Status.OPEN;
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
     * Creates a new task with minimal required fields.
     * 
     * @param title The task title
     * @param creatorUserId The user creating the task
     * @return A new Task instance
     */
    public static Task createNew(String title, String creatorUserId) {
        Task task = new Task();
        task.title = title;
        task.creatorUserId = creatorUserId;
        task.status = Status.OPEN;
        task.priority = Priority.MEDIUM;
        task.done = false;
        task.createdAt = LocalDateTime.now();
        task.updatedAt = LocalDateTime.now();
        return task;
    }

    // ========= Domain Business Logic Methods =========
    
    /**
     * Starts the task (transitions to IN_PROGRESS).
     * 
     * @param operatorUserId The user starting the task
     */
    public void start(String operatorUserId) {
        requireNotDoneOrCanceled();
        transition(Status.IN_PROGRESS, operatorUserId, "start");
    }

    /**
     * Marks the task as complete.
     * 
     * @param operatorUserId The user completing the task
     */
    public void complete(String operatorUserId) {
        requireNotCanceled();
        transition(Status.DONE, operatorUserId, "complete");
        this.done = true; // Sync legacy field
    }

    /**
     * Cancels the task with a reason.
     * 
     * @param operatorUserId The user canceling the task
     * @param reason The cancellation reason
     */
    public void cancel(String operatorUserId, String reason) {
        transition(Status.CANCELED, operatorUserId, "cancel: " + safe(reason));
    }

    /**
     * Blocks the task with a reason.
     * 
     * @param operatorUserId The user blocking the task
     * @param reason The blocking reason
     */
    public void block(String operatorUserId, String reason) {
        requireNotDoneOrCanceled();
        transition(Status.BLOCKED, operatorUserId, "block: " + safe(reason));
    }

    /**
     * Reopens a completed or canceled task.
     * 
     * @param operatorUserId The user reopening the task
     */
    public void reopen(String operatorUserId) {
        if (this.status == Status.DONE || this.status == Status.CANCELED) {
            transition(Status.OPEN, operatorUserId, "reopen");
            this.done = false; // Sync legacy field
        }
    }

    /**
     * Checks if the task is overdue.
     * 
     * @return true if task is past due date and not completed/canceled
     */
    public boolean isOverdue() {
        if (dueAt != null) {
            return LocalDateTime.now().isAfter(dueAt) 
                && status != Status.DONE 
                && status != Status.CANCELED;
        }
        if (dueDate != null) {
            LocalDateTime dueCombined = dueTime != null 
                ? LocalDateTime.of(dueDate, dueTime)
                : dueDate.atStartOfDay();
            return LocalDateTime.now().isAfter(dueCombined)
                && status != Status.DONE
                && status != Status.CANCELED;
        }
        return false;
    }

    /**
     * Changes the task title.
     * 
     * @param newTitle The new title
     * @param operatorUserId The user making the change
     */
    public void retitle(String newTitle, String operatorUserId) {
        requireNonBlank(newTitle, "title");
        recordChange("title", this.title, newTitle, operatorUserId);
        this.title = newTitle;
        touch();
    }

    /**
     * Reassigns the task to a different user.
     * 
     * @param newAssigneeUserId The new assignee
     * @param operatorUserId The user making the change
     */
    public void reassign(String newAssigneeUserId, String operatorUserId) {
        recordChange("assigneeUserId", this.assigneeUserId, newAssigneeUserId, operatorUserId);
        this.assigneeUserId = newAssigneeUserId;
        touch();
    }

    /**
     * Changes the task priority.
     * 
     * @param newPriority The new priority
     * @param operatorUserId The user making the change
     */
    public void reprioritize(Priority newPriority, String operatorUserId) {
        Objects.requireNonNull(newPriority, "priority");
        recordChange("priority", String.valueOf(this.priority), String.valueOf(newPriority), operatorUserId);
        this.priority = newPriority;
        touch();
    }

    /**
     * Sets the combined due date-time.
     * 
     * @param newDue The new due date-time
     * @param operatorUserId The user making the change
     */
    public void setDueAt(LocalDateTime newDue, String operatorUserId) {
        recordChange("dueAt", String.valueOf(this.dueAt), String.valueOf(newDue), operatorUserId);
        this.dueAt = newDue;
        touch();
    }

    /**
     * Adds a tag to the task.
     * 
     * @param tag The tag to add
     * @param operatorUserId The user adding the tag
     */
    public void addTag(String tag, String operatorUserId) {
        if (tagList == null) tagList = new ArrayList<>();
        if (!tagList.contains(tag)) {
            tagList.add(tag);
            recordChange("tagList", null, "add:" + tag, operatorUserId);
            touch();
        }
    }

    /**
     * Removes a tag from the task.
     * 
     * @param tag The tag to remove
     * @param operatorUserId The user removing the tag
     */
    public void removeTag(String tag, String operatorUserId) {
        if (tagList != null && tagList.remove(tag)) {
            recordChange("tagList", "remove:" + tag, null, operatorUserId);
            touch();
        }
    }

    /**
     * Adds an attachment URL.
     * 
     * @param url The attachment URL
     * @param operatorUserId The user adding the attachment
     */
    public void addAttachment(String url, String operatorUserId) {
        if (attachmentUrls == null) attachmentUrls = new ArrayList<>();
        attachmentUrls.add(url);
        recordChange("attachmentUrls", null, "add:" + url, operatorUserId);
        touch();
    }

    /**
     * Adds a comment ID reference.
     * 
     * @param commentId The comment ID
     */
    public void addCommentId(String commentId) {
        if (commentIds == null) commentIds = new ArrayList<>();
        commentIds.add(commentId);
        touch();
    }

    // ========= Subtask Management Methods =========
    
    /**
     * Adds a new subtask to this task.
     * 
     * @param title The subtask title
     * @param operatorUserId The user creating the subtask
     * @return The newly created subtask
     */
    public Subtask addSubtask(String title, String operatorUserId) {
        requireNonBlank(title, "subtask title");
        if (subtasks == null) subtasks = new ArrayList<>();
        
        Subtask subtask = Subtask.createNew(title, this, operatorUserId);
        subtask.setSortOrder(subtasks.size()); // Set order based on current size
        subtasks.add(subtask);
        
        recordChange("subtasks", null, "add:" + title, operatorUserId);
        touch();
        return subtask;
    }

    /**
     * Removes a subtask from this task.
     * 
     * @param subtask The subtask to remove
     * @param operatorUserId The user removing the subtask
     */
    public void removeSubtask(Subtask subtask, String operatorUserId) {
        if (subtasks != null && subtasks.remove(subtask)) {
            recordChange("subtasks", "remove:" + subtask.getTitle(), null, operatorUserId);
            touch();
        }
    }

    /**
     * Gets all subtasks for this task.
     * 
     * @return Unmodifiable list of subtasks
     */
    public List<Subtask> getSubtasks() {
        return subtasks != null ? Collections.unmodifiableList(subtasks) : Collections.emptyList();
    }

    /**
     * Gets the count of completed subtasks.
     * 
     * @return Number of completed subtasks
     */
    public int getCompletedSubtasksCount() {
        if (subtasks == null) return 0;
        return (int) subtasks.stream().filter(Subtask::isCompleted).count();
    }

    /**
     * Gets the total count of subtasks.
     * 
     * @return Total number of subtasks
     */
    public int getTotalSubtasksCount() {
        return subtasks != null ? subtasks.size() : 0;
    }

    /**
     * Checks if this task has any subtasks.
     * 
     * @return true if task has subtasks, false otherwise
     */
    public boolean hasSubtasks() {
        return subtasks != null && !subtasks.isEmpty();
    }

    /**
     * Calculates the completion percentage based on subtasks.
     * 
     * @return Completion percentage (0-100)
     */
    public double getSubtaskCompletionPercentage() {
        if (subtasks == null || subtasks.isEmpty()) {
            return 0.0;
        }
        return (double) getCompletedSubtasksCount() / getTotalSubtasksCount() * 100.0;
    }

    /**
     * Checks if all subtasks are completed.
     * 
     * @return true if all subtasks are completed or no subtasks exist
     */
    public boolean areAllSubtasksCompleted() {
        if (subtasks == null || subtasks.isEmpty()) {
            return true; // No subtasks means "all" are completed
        }
        return subtasks.stream().allMatch(Subtask::isCompleted);
    }

    /**
     * Gets subtasks by status.
     * 
     * @param status The status to filter by
     * @return List of subtasks with the specified status
     */
    public List<Subtask> getSubtasksByStatus(Subtask.Status status) {
        if (subtasks == null) return Collections.emptyList();
        return subtasks.stream()
                .filter(subtask -> subtask.getStatus() == status)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Reorders subtasks by updating their sort order.
     * 
     * @param subtaskIds List of subtask IDs in the desired order
     * @param operatorUserId The user performing the reorder
     */
    public void reorderSubtasks(List<Long> subtaskIds, String operatorUserId) {
        if (subtasks == null || subtaskIds == null) return;
        
        // Create a map of ID to subtask for quick lookup
        Map<Long, Subtask> subtaskMap = subtasks.stream()
                .collect(java.util.stream.Collectors.toMap(Subtask::getId, s -> s));
        
        // Update sort order based on the provided order
        for (int i = 0; i < subtaskIds.size(); i++) {
            Subtask subtask = subtaskMap.get(subtaskIds.get(i));
            if (subtask != null) {
                subtask.setSortOrder(i);
            }
        }
        
        recordChange("subtasks", null, "reorder", operatorUserId);
        touch();
    }

    // ========= Internal Helper Methods =========
    
    private void transition(Status newStatus, String operatorUserId, String reason) {
        recordChange("status", String.valueOf(this.status), String.valueOf(newStatus),
                operatorUserId, reason);
        this.status = newStatus;
        touch();
    }

    private void requireNotDoneOrCanceled() {
        if (status == Status.DONE || status == Status.CANCELED) {
            throw new IllegalStateException("Task is already " + status + ", operation not allowed.");
        }
    }

    private void requireNotCanceled() {
        if (status == Status.CANCELED) {
            throw new IllegalStateException("Task is canceled, operation not allowed.");
        }
    }

    private void requireNonBlank(String v, String name) {
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " cannot be blank");
        }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private void touch() {
        this.updatedAt = LocalDateTime.now();
    }

    private void recordChange(String field, String oldVal, String newVal, String operatorUserId) {
        recordChange(field, oldVal, newVal, operatorUserId, null);
    }

    private void recordChange(String field, String oldVal, String newVal, String operatorUserId, String note) {
        if (changeHistory == null) changeHistory = new ArrayList<>();
        changeHistory.add(new ChangeRecord(LocalDateTime.now(), field, oldVal, newVal, operatorUserId, note));
    }

    // ========= ChangeRecord Embeddable =========
    
    /**
     * Represents a single change in the task's history.
     */
    @Embeddable
    public static class ChangeRecord implements Serializable {
        
        @Column(name = "changed_at")
        private LocalDateTime at;
        
        @Column(name = "field_name")
        private String field;
        
        @Column(name = "old_value", length = 500)
        private String oldValue;
        
        @Column(name = "new_value", length = 500)
        private String newValue;
        
        @Column(name = "operator_user_id")
        private String operatorUserId;
        
        @Column(name = "note", length = 1000)
        private String note;

        /**
         * Default constructor for JPA.
         */
        public ChangeRecord() {
        }

        /**
         * Parameterized constructor.
         */
        public ChangeRecord(LocalDateTime at, String field, String oldValue, String newValue,
                            String operatorUserId, String note) {
            this.at = at;
            this.field = field;
            this.oldValue = oldValue;
            this.newValue = newValue;
            this.operatorUserId = operatorUserId;
            this.note = note;
        }

        public LocalDateTime getAt() { return at; }
        public void setAt(LocalDateTime at) { this.at = at; }
        
        public String getField() { return field; }
        public void setField(String field) { this.field = field; }
        
        public String getOldValue() { return oldValue; }
        public void setOldValue(String oldValue) { this.oldValue = oldValue; }
        
        public String getNewValue() { return newValue; }
        public void setNewValue(String newValue) { this.newValue = newValue; }
        
        public String getOperatorUserId() { return operatorUserId; }
        public void setOperatorUserId(String operatorUserId) { this.operatorUserId = operatorUserId; }
        
        public String getNote() { return note; }
        public void setNote(String note) { this.note = note; }
    }

    // ========= Getters & Setters =========
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    // Legacy getter for backward compatibility
    public Long getTaskId() { return id; }
    public void setTaskId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCreatorUserId() { return creatorUserId; }
    public void setCreatorUserId(String creatorUserId) { this.creatorUserId = creatorUserId; }

    public String getAssigneeUserId() { return assigneeUserId; }
    public void setAssigneeUserId(String assigneeUserId) { this.assigneeUserId = assigneeUserId; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public Entityy getEntityy() { return entityy; }
    public void setEntityy(Entityy entityy) { this.entityy = entityy; }

    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }

    public boolean isDone() { return done; }
    public void setDone(boolean done) { 
        this.done = done;
        // Sync with status enum
        if (done && status != Status.DONE) {
            this.status = Status.DONE;
        } else if (!done && status == Status.DONE) {
            this.status = Status.OPEN;
        }
    }

    public Integer getDifficulty() { return difficulty; }
    public void setDifficulty(Integer difficulty) { this.difficulty = difficulty; }

    public Integer getExp() { return exp; }
    public void setExp(Integer exp) { this.exp = exp; }

    public List<String> getTagList() { 
        return tagList != null ? Collections.unmodifiableList(tagList) : Collections.emptyList(); 
    }
    public void setTagList(List<String> tagList) { this.tagList = tagList; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalTime getDueTime() { return dueTime; }
    public void setDueTime(LocalTime dueTime) { this.dueTime = dueTime; }

    public LocalDateTime getDueAt() { return dueAt; }
    public void setDueAt(LocalDateTime dueAt) { this.dueAt = dueAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<String> getAttachmentUrls() { 
        return attachmentUrls != null ? Collections.unmodifiableList(attachmentUrls) : Collections.emptyList(); 
    }
    public void setAttachmentUrls(List<String> attachmentUrls) { this.attachmentUrls = attachmentUrls; }

    public List<String> getCommentIds() { 
        return commentIds != null ? Collections.unmodifiableList(commentIds) : Collections.emptyList(); 
    }
    public void setCommentIds(List<String> commentIds) { this.commentIds = commentIds; }

    public void setSubtasks(List<Subtask> subtasks) { this.subtasks = subtasks; }

    public List<ChangeRecord> getChangeHistory() { 
        return changeHistory != null ? Collections.unmodifiableList(changeHistory) : Collections.emptyList(); 
    }
    public void setChangeHistory(List<ChangeRecord> changeHistory) { this.changeHistory = changeHistory; }

    // ========= Object Methods =========
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task)) return false;
        Task task = (Task) o;
        return Objects.equals(id, task.id);
    }

    @Override
    public int hashCode() { 
        return Objects.hash(id); 
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", priority=" + priority +
                ", done=" + done +
                ", difficulty=" + difficulty +
                ", exp=" + exp +
                ", assigneeUserId='" + assigneeUserId + '\'' +
                ", dueDate=" + dueDate +
                ", dueTime=" + dueTime +
                ", dueAt=" + dueAt +
                '}';
    }
}