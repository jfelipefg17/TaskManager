package team22.project.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import team22.project.Model.Task;
import team22.project.Model.User;
import team22.project.Repository.TaskRepository;
import team22.project.Repository.UserRepository;

import jakarta.mail.MessagingException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service responsible for sending scheduled task reminder emails.
 * Runs daily at 12:01 AM to check for tasks due the next day and sends reminders.
 */
@Service
public class TaskReminderService {

    private static final Logger logger = Logger.getLogger(TaskReminderService.class.getName());

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    /**
     * Scheduled method that runs every day at 12:01 AM (00:01).
     * Checks for tasks due tomorrow and sends reminder emails to assigned users.
     */
    @Scheduled(cron = "0 1 0 * * ?") // Runs at 00:01:00 every day
    public void sendDailyTaskReminders() {
        logger.info("Starting daily task reminder check...");
        
        try {
            LocalDate tomorrow = LocalDate.now().plusDays(1);
            List<Task> tasksDueTomorrow = findTasksDueOnDate(tomorrow);
            
            logger.info(String.format("Found %d tasks due tomorrow (%s)", 
                tasksDueTomorrow.size(), tomorrow));
            
            for (Task task : tasksDueTomorrow) {
                sendTaskReminder(task);
            }
            
            logger.info("Daily task reminder check completed successfully");
            
        } catch (Exception e) {
            logger.severe("Error during daily task reminder check: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Finds all tasks that are due on a specific date and not yet completed or canceled.
     */
    private List<Task> findTasksDueOnDate(LocalDate date) {
        // Find tasks where:
        // 1. dueDate matches the target date, OR
        // 2. dueAt is within the target date
        // 3. Task is not DONE or CANCELED
        // 4. Task has an assignee (someone to send reminder to)
        
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        return taskRepository.findTasksDueOnDate(date, startOfDay, endOfDay);
    }

    /**
     * Sends a reminder email for a specific task.
     */
    private void sendTaskReminder(Task task) {
        try {
            if (task.getAssigneeUserId() == null || task.getAssigneeUserId().trim().isEmpty()) {
                logger.warning(String.format("Task %d has no assignee, skipping reminder", task.getId()));
                return;
            }

            User assignee = userRepository.findByUsername(task.getAssigneeUserId()).orElse(null);
            if (assignee == null) {
                logger.warning(String.format("User %s not found for task %d", 
                    task.getAssigneeUserId(), task.getId()));
                return;
            }

            String recipientEmail = assignee.getEmail();
            if (recipientEmail == null || recipientEmail.trim().isEmpty()) {
                logger.warning(String.format("User %s has no email address, skipping reminder for task %d", 
                    task.getAssigneeUserId(), task.getId()));
                return;
            }

            String subject = "Task Reminder: " + task.getTitle() + " is due tomorrow";
            String emailBody = buildReminderEmailBody(task, assignee);

            team22.project.DTO.EmailDto emailDto = new team22.project.DTO.EmailDto(
                recipientEmail, subject, emailBody, false);
            
            try {
                emailService.sendEmail(emailDto);
                logger.info(String.format("Reminder email sent for task %d to %s (%s)", 
                    task.getId(), assignee.getUsername(), recipientEmail));
            } catch (MessagingException e) {
                logger.severe(String.format("Failed to send reminder email for task %d: %s", 
                    task.getId(), e.getMessage()));
            }

        } catch (Exception e) {
            logger.severe(String.format("Unexpected error sending reminder for task %d: %s", 
                task.getId(), e.getMessage()));
        }
    }

    /**
     * Builds the email body content for a task reminder.
     */
    private String buildReminderEmailBody(Task task, User assignee) {
        StringBuilder body = new StringBuilder();
        
        body.append("Hello ").append(assignee.getUsername()).append(",\n\n");
        
        body.append("This is a friendly reminder that you have a task due tomorrow:\n\n");
        
        body.append("Task: ").append(task.getTitle()).append("\n");
        
        if (task.getDescription() != null && !task.getDescription().trim().isEmpty()) {
            body.append("Description: ").append(task.getDescription()).append("\n");
        }
        
        // Format due date/time information
        if (task.getDueAt() != null) {
            body.append("Due: ").append(task.getDueAt().toString()).append("\n");
        } else if (task.getDueDate() != null) {
            if (task.getDueTime() != null) {
                body.append("Due: ").append(task.getDueDate().toString())
                    .append(" at ").append(task.getDueTime().toString()).append("\n");
            } else {
                body.append("Due Date: ").append(task.getDueDate().toString()).append("\n");
            }
        }
        
        if (task.getPriority() != null) {
            body.append("Priority: ").append(task.getPriority().toString()).append("\n");
        }
        
        if (task.getDifficulty() != null) {
            body.append("Difficulty: ").append(task.getDifficulty()).append("/10\n");
        }
        
        if (task.getExp() != null && task.getExp() > 0) {
            body.append("Reward: ").append(task.getExp()).append(" EXP\n");
        }
        
        body.append("\nPlease make sure to complete this task on time.\n\n");
        
        body.append("You can view and manage your tasks at: http://localhost:5173\n\n");
        
        body.append("Best regards,\n");
        body.append("Infinite Task Leveling Team");
        
        return body.toString();
    }

    /**
     * Manual method to trigger reminder check (useful for testing).
     * This method can be called from a controller for testing purposes.
     */
    public void triggerManualReminderCheck() {
        logger.info("Manual task reminder check triggered");
        sendDailyTaskReminders();
    }

    /**
     * Send reminder for a specific task (useful for testing).
     */
    public void sendReminderForTask(Long taskId) throws Exception {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new IllegalArgumentException("Task not found: " + taskId));
        
        sendTaskReminder(task);
        logger.info("Manual reminder sent for task: " + taskId);
    }
}