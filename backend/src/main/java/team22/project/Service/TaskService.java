package team22.project.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team22.project.DTO.TaskRequestDto;
import team22.project.DTO.TaskResponseDto;
import team22.project.Model.Task;
import team22.project.Model.Entityy;
import team22.project.Repository.TaskRepository;
import team22.project.Repository.EntityyRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepo;
    private final EntityyRepository entityyRepo;

    public TaskService(TaskRepository taskRepo, EntityyRepository entityyRepo) {
        this.taskRepo = taskRepo;
        this.entityyRepo = entityyRepo;
    }

    // ======== Queries ========
    @Transactional(readOnly = true)
    public List<TaskResponseDto> list() {
        return taskRepo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TaskResponseDto get(Long id) {
        return toDto(require(id));
    }

    // ======== Commands ========
    public TaskResponseDto create(TaskRequestDto req) {
        Task t = new Task();
        applyUpserts(t, req);
        return toDto(taskRepo.save(t));
    }

    public TaskResponseDto update(Long id, TaskRequestDto req) {
        Task t = require(id);
        applyUpserts(t, req);
        return toDto(taskRepo.save(t));
    }

    public void delete(Long id) {
        if (!taskRepo.existsById(id)) {
            throw new NoSuchElementException("Task not found: " + id);
        }
        taskRepo.deleteById(id);
    }

    // ======== Helpers ========
    private Task require(Long id) {
        return taskRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Task not found: " + id));
    }

    private void applyUpserts(Task t, TaskRequestDto req) {
        // title
        if (req.getTitle() != null) {
            t.setTitle(req.getTitle());
        }
        // done
        if (req.getDone() != null) {
            t.setDone(req.getDone());
        }
        // difficulty
        if (req.getDifficulty() != null) {
            t.setDifficulty(req.getDifficulty());
        }
        // exp
        if (req.getExp() != null) {
            t.setExp(req.getExp());
        }
        if (req.getEntityyId() != null) {
            if (req.getEntityyId() <= 0) {
                t.setEntityy(null);
            } else {
                // Try to find the Entityy, but don't throw exception if not found - just set to null
                Entityy e = entityyRepo.findById(req.getEntityyId().intValue()).orElse(null);
                t.setEntityy(e);
            }
        }
        applyDueFields(t, req.getDueDate(), req.getDueTime());
    }

    private void applyDueFields(Task t, String dueDate, String dueTime) {
        if (dueDate != null) {
            if (dueDate.isBlank()) t.setDueDate(null);
            else t.setDueDate(LocalDate.parse(dueDate));
        }
        if (dueTime != null) {
            if (dueTime.isBlank()) t.setDueTime(null);
            else {
                String v = dueTime;
                if (v.length() == 5) v = v + ":00"; // HH:mm -> HH:mm:ss
                t.setDueTime(LocalTime.parse(v));
            }
        }
    }

    private TaskResponseDto toDto(Task t) {
        TaskResponseDto d = new TaskResponseDto();
        d.setId(t.getId());
        d.setTitle(t.getTitle());
        d.setDone(t.isDone());
        d.setDifficulty(t.getDifficulty());
        d.setExp(t.getExp());
        d.setEntityyId(t.getEntityy() == null ? null : (long) t.getEntityy().getId());
        d.setDueDate(t.getDueDate() == null ? null : t.getDueDate().toString());
        d.setDueTime(t.getDueTime() == null ? null : t.getDueTime().toString());
        return d;
    }

    // ======== Legacy DTO Support for Controller Compatibility ========
    
    public team22.project.DTO.TaskDto createTask(team22.project.DTO.TaskDto taskDto) {
        TaskRequestDto req = convertToRequestDto(taskDto);
        TaskResponseDto resp = create(req);
        return convertToTaskDto(resp);
    }

    public java.util.List<team22.project.DTO.TaskDto> getAllTasks() {
        return list().stream().map(this::convertToTaskDto).collect(java.util.stream.Collectors.toList());
    }

    public team22.project.DTO.TaskDto getTaskById(Long id) {
        TaskResponseDto resp = get(id);
        return convertToTaskDto(resp);
    }

    public team22.project.DTO.TaskDto updateTask(Long id, team22.project.DTO.TaskDto taskDto) {
        TaskRequestDto req = convertToRequestDto(taskDto);
        TaskResponseDto resp = update(id, req);
        return convertToTaskDto(resp);
    }

    public void deleteTask(Long id) {
        delete(id);
    }

    private TaskRequestDto convertToRequestDto(team22.project.DTO.TaskDto taskDto) {
        TaskRequestDto req = new TaskRequestDto();
        req.setTitle(taskDto.getTitle() != null ? taskDto.getTitle() : "Task");
        req.setDone(taskDto.isDone());
        req.setDifficulty(taskDto.getDifficulty());
        req.setExp(taskDto.getExp());
        // Only set entityyId if it's not null - don't use a default value
        req.setEntityyId(taskDto.getEntityyId() != null ? (long) taskDto.getEntityyId() : null);
        if (taskDto.getDueDate() != null) {
            // Convert LocalDate to string
            req.setDueDate(taskDto.getDueDate().toString());
        }
        if (taskDto.getDueTime() != null) {
            // Convert LocalTime to string
            req.setDueTime(taskDto.getDueTime().toString());
        }
        return req;
    }

    private team22.project.DTO.TaskDto convertToTaskDto(TaskResponseDto resp) {
        team22.project.DTO.TaskDto dto = new team22.project.DTO.TaskDto();
        dto.setId(resp.getId());
        dto.setTitle(resp.getTitle());
        // TaskResponseDto doesn't have description, so set empty description
        dto.setDescription("");
        dto.setDone(resp.isDone());
        dto.setDifficulty(resp.getDifficulty() != null ? resp.getDifficulty() : 0);
        dto.setExp(resp.getExp() != null ? resp.getExp() : 0);
        dto.setEntityyId(resp.getEntityyId() != null ? resp.getEntityyId().intValue() : 0);
        if (resp.getDueDate() != null) {
            try {
                // Convert LocalDate string to LocalDate
                dto.setDueDate(java.time.LocalDate.parse(resp.getDueDate()));
            } catch (java.time.format.DateTimeParseException e) {
                // Handle parsing error
                dto.setDueDate(null);
            }
        }
        if (resp.getDueTime() != null) {
            try {
                // Convert LocalTime string to LocalTime
                dto.setDueTime(java.time.LocalTime.parse(resp.getDueTime()));
            } catch (java.time.format.DateTimeParseException e) {
                // Handle parsing error
                dto.setDueTime(null);
            }
        }
        return dto;
    }

    // ======== Subtask Integration Methods ========

    /**
     * Gets the completion percentage of subtasks for a given task.
     */
    @Transactional(readOnly = true)
    public double getSubtaskCompletionPercentage(Long taskId) {
        Task task = require(taskId);
        return task.getSubtaskCompletionPercentage();
    }

    /**
     * Checks if a task has any subtasks.
     */
    @Transactional(readOnly = true)
    public boolean hasSubtasks(Long taskId) {
        Task task = require(taskId);
        return task.hasSubtasks();
    }

    /**
     * Gets the count of subtasks for a given task.
     */
    @Transactional(readOnly = true)
    public int getSubtaskCount(Long taskId) {
        Task task = require(taskId);
        return task.getSubtasks() != null ? task.getSubtasks().size() : 0;
    }

    /**
     * Checks if all subtasks of a task are completed.
     */
    @Transactional(readOnly = true)
    public boolean areAllSubtasksCompleted(Long taskId) {
        Task task = require(taskId);
        return task.getSubtaskCompletionPercentage() >= 100.0;
    }

    /**
     * Enhanced task DTO with subtask information.
     */
    public TaskWithSubtasksDto getTaskWithSubtasksInfo(Long taskId) {
        TaskResponseDto taskDto = get(taskId);
        Task task = require(taskId);
        
        TaskWithSubtasksDto result = new TaskWithSubtasksDto();
        result.setTask(convertToTaskDto(taskDto));
        result.setSubtaskCount(task.getSubtasks() != null ? task.getSubtasks().size() : 0);
        result.setSubtaskCompletionPercentage(task.getSubtaskCompletionPercentage());
        result.setHasSubtasks(task.hasSubtasks());
        
        return result;
    }

    /**
     * Gets all tasks with their subtask information.
     */
    @Transactional(readOnly = true)
    public List<TaskWithSubtasksDto> getAllTasksWithSubtasksInfo() {
        return taskRepo.findAll().stream()
                .map(task -> {
                    TaskWithSubtasksDto dto = new TaskWithSubtasksDto();
                    dto.setTask(convertToTaskDto(toDto(task)));
                    dto.setSubtaskCount(task.getSubtasks() != null ? task.getSubtasks().size() : 0);
                    dto.setSubtaskCompletionPercentage(task.getSubtaskCompletionPercentage());
                    dto.setHasSubtasks(task.hasSubtasks());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    // Inner class for enhanced task DTO with subtask information
    public static class TaskWithSubtasksDto {
        private team22.project.DTO.TaskDto task;
        private int subtaskCount;
        private double subtaskCompletionPercentage;
        private boolean hasSubtasks;

        // Constructors
        public TaskWithSubtasksDto() {}

        // Getters and setters
        public team22.project.DTO.TaskDto getTask() { return task; }
        public void setTask(team22.project.DTO.TaskDto task) { this.task = task; }
        public int getSubtaskCount() { return subtaskCount; }
        public void setSubtaskCount(int subtaskCount) { this.subtaskCount = subtaskCount; }
        public double getSubtaskCompletionPercentage() { return subtaskCompletionPercentage; }
        public void setSubtaskCompletionPercentage(double subtaskCompletionPercentage) { this.subtaskCompletionPercentage = subtaskCompletionPercentage; }
        public boolean isHasSubtasks() { return hasSubtasks; }
        public void setHasSubtasks(boolean hasSubtasks) { this.hasSubtasks = hasSubtasks; }
    }
}