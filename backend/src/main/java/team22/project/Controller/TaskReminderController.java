package team22.project.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team22.project.Service.TaskReminderService;

/**
 * REST Controller for managing task reminder functionality.
 * Provides endpoints for testing and manually triggering reminders.
 */
@RestController
@RequestMapping("/api/task-reminders")
@CrossOrigin(origins = "*")
public class TaskReminderController {

    @Autowired
    private TaskReminderService taskReminderService;

    /**
     * Manually trigger the daily reminder check.
     * Useful for testing the reminder functionality.
     * GET /api/task-reminders/trigger
     */
    @GetMapping("/trigger")
    public ResponseEntity<String> triggerReminders() {
        try {
            taskReminderService.triggerManualReminderCheck();
            return ResponseEntity.ok("Daily reminder check triggered successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to trigger reminder check: " + e.getMessage());
        }
    }

    /**
     * Send a reminder for a specific task by ID.
     * Useful for testing individual task reminders.
     * POST /api/task-reminders/send/{taskId}
     */
    @PostMapping("/send/{taskId}")
    public ResponseEntity<String> sendTaskReminder(@PathVariable Long taskId) {
        try {
            taskReminderService.sendReminderForTask(taskId);
            return ResponseEntity.ok("Reminder sent successfully for task " + taskId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found: " + taskId);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send reminder for task " + taskId + ": " + e.getMessage());
        }
    }

    /**
     * Get information about the task reminder service.
     * GET /api/task-reminders/info
     */
    @GetMapping("/info")
    public ResponseEntity<String> getInfo() {
        String info = "Task Reminder Service Information:\n\n" +
                "- Automatic reminders are sent daily at 00:01 (12:01 AM)\n" +
                "- Reminders are sent for tasks due the next day\n" +
                "- Only tasks with assigned users will receive reminders\n" +
                "- Users must have valid email addresses\n" +
                "- Tasks with status DONE or CANCELED are excluded\n\n" +
                "Available endpoints:\n" +
                "- GET /api/task-reminders/trigger - Manually trigger reminder check\n" +
                "- POST /api/task-reminders/send/{taskId} - Send reminder for specific task\n" +
                "- GET /api/task-reminders/info - Get this information";

        return ResponseEntity.ok(info);
    }

    /**
     * Health check endpoint for the reminder service.
     * GET /api/task-reminders/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Task Reminder Service is running and healthy");
    }
}