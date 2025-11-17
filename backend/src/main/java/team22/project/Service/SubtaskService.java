package team22.project.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team22.project.DTO.SubtaskDto;
import team22.project.Model.Subtask;
import team22.project.Model.Task;
import team22.project.Repository.SubtaskRepository;
import team22.project.Repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for handling subtask business logic.
 * Provides methods for CRUD operations and subtask management.
 */
@Service
@Transactional
public class SubtaskService {

    @Autowired
    private SubtaskRepository subtaskRepository;

    @Autowired
    private TaskRepository taskRepository;

    /**
     * Creates a new subtask for a parent task.
     */
    public SubtaskDto createSubtask(Long parentTaskId, SubtaskDto subtaskDto, String operatorUserId) {
        Task parentTask = taskRepository.findById(parentTaskId)
                .orElseThrow(() -> new IllegalArgumentException("Parent task not found: " + parentTaskId));

        // Create subtask through the parent task's business logic
        Subtask subtask = parentTask.addSubtask(subtaskDto.getTitle(), operatorUserId);
        
        // Set additional properties
        if (subtaskDto.getDescription() != null) {
            subtask.setDescription(subtaskDto.getDescription());
        }
        if (subtaskDto.getPriority() != null) {
            subtask.setPriority(subtaskDto.getPriority());
        }
        if (subtaskDto.getAssigneeUserId() != null) {
            subtask.setAssigneeUserId(subtaskDto.getAssigneeUserId());
        }
        if (subtaskDto.getEstimatedEffort() != null) {
            subtask.setEstimatedEffort(subtaskDto.getEstimatedEffort());
        }

        // Save parent task (which will cascade to subtask)
        taskRepository.save(parentTask);
        
        return SubtaskDto.fromEntity(subtask);
    }

    /**
     * Updates an existing subtask.
     */
    public SubtaskDto updateSubtask(Long subtaskId, SubtaskDto subtaskDto, String operatorUserId) {
        Subtask subtask = subtaskRepository.findById(subtaskId)
                .orElseThrow(() -> new IllegalArgumentException("Subtask not found: " + subtaskId));

        // Update fields
        if (subtaskDto.getTitle() != null && !subtaskDto.getTitle().trim().isEmpty()) {
            subtask.retitle(subtaskDto.getTitle(), operatorUserId);
        }
        if (subtaskDto.getDescription() != null) {
            subtask.setDescription(subtaskDto.getDescription());
        }
        if (subtaskDto.getPriority() != null) {
            subtask.reprioritize(subtaskDto.getPriority(), operatorUserId);
        }
        if (subtaskDto.getAssigneeUserId() != null) {
            subtask.reassign(subtaskDto.getAssigneeUserId(), operatorUserId);
        }
        if (subtaskDto.getEstimatedEffort() != null) {
            subtask.updateEstimatedEffort(subtaskDto.getEstimatedEffort(), operatorUserId);
        }
        if (subtaskDto.getActualTimeSpent() != null) {
            subtask.updateActualTimeSpent(subtaskDto.getActualTimeSpent(), operatorUserId);
        }

        subtaskRepository.save(subtask);
        return SubtaskDto.fromEntity(subtask);
    }

    /**
     * Updates subtask status.
     */
    public SubtaskDto updateSubtaskStatus(Long subtaskId, Subtask.Status newStatus, String operatorUserId) {
        Subtask subtask = subtaskRepository.findById(subtaskId)
                .orElseThrow(() -> new IllegalArgumentException("Subtask not found: " + subtaskId));

        switch (newStatus) {
            case IN_PROGRESS:
                subtask.start(operatorUserId);
                break;
            case DONE:
                subtask.complete(operatorUserId);
                break;
            case CANCELED:
                subtask.cancel(operatorUserId);
                break;
            case TODO:
                subtask.reopen(operatorUserId);
                break;
        }

        subtaskRepository.save(subtask);
        return SubtaskDto.fromEntity(subtask);
    }

    /**
     * Deletes a subtask.
     */
    public void deleteSubtask(Long subtaskId, String operatorUserId) {
        Subtask subtask = subtaskRepository.findById(subtaskId)
                .orElseThrow(() -> new IllegalArgumentException("Subtask not found: " + subtaskId));

        Task parentTask = subtask.getParentTask();
        parentTask.removeSubtask(subtask, operatorUserId);
        
        taskRepository.save(parentTask);
    }

    /**
     * Gets all subtasks for a parent task.
     */
    @Transactional(readOnly = true)
    public List<SubtaskDto> getSubtasksByParentTask(Long parentTaskId) {
        List<Subtask> subtasks = subtaskRepository.findByParentTaskId(parentTaskId);
        return subtasks.stream()
                .map(SubtaskDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Gets subtasks by status for a parent task.
     */
    @Transactional(readOnly = true)
    public List<SubtaskDto> getSubtasksByParentTaskAndStatus(Long parentTaskId, Subtask.Status status) {
        List<Subtask> subtasks = subtaskRepository.findByParentTaskIdAndStatus(parentTaskId, status);
        return subtasks.stream()
                .map(SubtaskDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Gets all subtasks assigned to a user.
     */
    @Transactional(readOnly = true)
    public List<SubtaskDto> getSubtasksByAssignee(String userId) {
        List<Subtask> subtasks = subtaskRepository.findByAssigneeUserId(userId);
        return subtasks.stream()
                .map(SubtaskDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Gets subtasks assigned to a user with specific status.
     */
    @Transactional(readOnly = true)
    public List<SubtaskDto> getSubtasksByAssigneeAndStatus(String userId, Subtask.Status status) {
        List<Subtask> subtasks = subtaskRepository.findByAssigneeUserIdAndStatus(userId, status);
        return subtasks.stream()
                .map(SubtaskDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Gets a single subtask by ID.
     */
    @Transactional(readOnly = true)
    public Optional<SubtaskDto> getSubtaskById(Long subtaskId) {
        return subtaskRepository.findById(subtaskId)
                .map(SubtaskDto::fromEntity);
    }

    /**
     * Reorders subtasks within a parent task.
     */
    public void reorderSubtasks(Long parentTaskId, List<Long> subtaskIds, String operatorUserId) {
        Task parentTask = taskRepository.findById(parentTaskId)
                .orElseThrow(() -> new IllegalArgumentException("Parent task not found: " + parentTaskId));

        parentTask.reorderSubtasks(subtaskIds, operatorUserId);
        taskRepository.save(parentTask);
    }

    /**
     * Gets completion statistics for subtasks of a parent task.
     */
    @Transactional(readOnly = true)
    public SubtaskCompletionStats getSubtaskCompletionStats(Long parentTaskId) {
        int completedCount = subtaskRepository.countCompletedByParentTaskId(parentTaskId);
        int totalCount = subtaskRepository.countByParentTaskId(parentTaskId);
        double percentage = totalCount > 0 ? (double) completedCount / totalCount * 100.0 : 0.0;
        
        return new SubtaskCompletionStats(completedCount, totalCount, percentage);
    }

    /**
     * Gets subtasks that were recently updated.
     */
    @Transactional(readOnly = true)
    public List<SubtaskDto> getRecentlyUpdatedSubtasks(int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        List<Subtask> subtasks = subtaskRepository.findRecentlyUpdated(since);
        return subtasks.stream()
                .map(SubtaskDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Gets high priority incomplete subtasks.
     */
    @Transactional(readOnly = true)
    public List<SubtaskDto> getHighPriorityIncompleteSubtasks() {
        List<Subtask> subtasks = subtaskRepository.findHighPriorityIncomplete();
        return subtasks.stream()
                .map(SubtaskDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Gets in-progress subtasks for a user.
     */
    @Transactional(readOnly = true)
    public List<SubtaskDto> getInProgressSubtasksForUser(String userId) {
        List<Subtask> subtasks = subtaskRepository.findInProgressByAssigneeUserId(userId);
        return subtasks.stream()
                .map(SubtaskDto::fromEntity)
                .collect(Collectors.toList());
    }

    // Inner class for completion statistics
    public static class SubtaskCompletionStats {
        private final int completedCount;
        private final int totalCount;
        private final double completionPercentage;

        public SubtaskCompletionStats(int completedCount, int totalCount, double completionPercentage) {
            this.completedCount = completedCount;
            this.totalCount = totalCount;
            this.completionPercentage = completionPercentage;
        }

        public int getCompletedCount() { return completedCount; }
        public int getTotalCount() { return totalCount; }
        public double getCompletionPercentage() { return completionPercentage; }
        public int getRemainingCount() { return totalCount - completedCount; }
    }
}