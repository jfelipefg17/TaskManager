package team22.project.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team22.project.DTO.SubtaskDto;
import team22.project.Model.Subtask;
import team22.project.Service.SubtaskService;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for subtask management.
 * Provides endpoints for creating, reading, updating, and deleting subtasks.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SubtaskController {

    @Autowired
    private SubtaskService subtaskService;

    /**
     * Creates a new subtask for a parent task.
     * POST /api/tasks/{parentTaskId}/subtasks
     */
    @PostMapping("/tasks/{parentTaskId}/subtasks")
    public ResponseEntity<SubtaskDto> createSubtask(
            @PathVariable Long parentTaskId,
            @Valid @RequestBody SubtaskDto subtaskDto,
            @RequestParam(name = "operatorUserId", required = false, defaultValue = "system") String operatorUserId) {
        try {
            SubtaskDto createdSubtask = subtaskService.createSubtask(parentTaskId, subtaskDto, operatorUserId);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdSubtask);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets all subtasks for a parent task.
     * GET /api/tasks/{parentTaskId}/subtasks
     */
    @GetMapping("/tasks/{parentTaskId}/subtasks")
    public ResponseEntity<List<SubtaskDto>> getSubtasksByParentTask(@PathVariable Long parentTaskId) {
        try {
            List<SubtaskDto> subtasks = subtaskService.getSubtasksByParentTask(parentTaskId);
            return ResponseEntity.ok(subtasks);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets completion statistics for subtasks of a parent task.
     * GET /api/tasks/{parentTaskId}/subtasks/completion-stats
     */
    @GetMapping("/tasks/{parentTaskId}/subtasks/completion-stats")
    public ResponseEntity<SubtaskService.SubtaskCompletionStats> getSubtaskCompletionStats(
            @PathVariable Long parentTaskId) {
        try {
            SubtaskService.SubtaskCompletionStats stats = subtaskService.getSubtaskCompletionStats(parentTaskId);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates an existing subtask.
     * PUT /api/subtasks/{subtaskId}
     */
    @PutMapping("/subtasks/{subtaskId}")
    public ResponseEntity<SubtaskDto> updateSubtask(
            @PathVariable Long subtaskId,
            @Valid @RequestBody SubtaskDto subtaskDto,
            @RequestParam(name = "operatorUserId", required = false, defaultValue = "system") String operatorUserId) {
        try {
            SubtaskDto updatedSubtask = subtaskService.updateSubtask(subtaskId, subtaskDto, operatorUserId);
            return ResponseEntity.ok(updatedSubtask);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates subtask status.
     * PATCH /api/subtasks/{subtaskId}/status
     */
    @PatchMapping("/subtasks/{subtaskId}/status")
    public ResponseEntity<SubtaskDto> updateSubtaskStatus(
            @PathVariable Long subtaskId,
            @RequestParam Subtask.Status status,
            @RequestParam(name = "operatorUserId", required = false, defaultValue = "system") String operatorUserId) {
        try {
            SubtaskDto updatedSubtask = subtaskService.updateSubtaskStatus(subtaskId, status, operatorUserId);
            return ResponseEntity.ok(updatedSubtask);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets a subtask by ID.
     * GET /api/subtasks/{subtaskId}
     */
    @GetMapping("/subtasks/{subtaskId}")
    public ResponseEntity<SubtaskDto> getSubtaskById(@PathVariable Long subtaskId) {
        try {
            Optional<SubtaskDto> subtask = subtaskService.getSubtaskById(subtaskId);
            return subtask.map(ResponseEntity::ok)
                          .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Deletes a subtask.
     * DELETE /api/subtasks/{subtaskId}
     */
    @DeleteMapping("/subtasks/{subtaskId}")
    public ResponseEntity<Void> deleteSubtask(
            @PathVariable Long subtaskId,
            @RequestParam(name = "operatorUserId", required = false, defaultValue = "system") String operatorUserId) {
        try {
            subtaskService.deleteSubtask(subtaskId, operatorUserId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}