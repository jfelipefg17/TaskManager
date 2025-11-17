package team22.project.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team22.project.DTO.EmailDto;
import team22.project.Service.EmailService;

import jakarta.mail.MessagingException;

/**
 * REST Controller for handling email operations.
 * Provides endpoints for sending emails to users.
 */
@RestController
@RequestMapping("/api/email")
@CrossOrigin(origins = "*")
public class EmailController {

    @Autowired
    private EmailService emailService;

    /**
     * Sends a general email.
     * POST /api/email/send
     */
    @PostMapping("/send")
    public ResponseEntity<String> sendEmail(@RequestBody EmailDto emailDto) {
        try {
            emailService.sendEmail(emailDto);
            return ResponseEntity.ok("Email sent successfully to " + emailDto.getTo());
        } catch (MessagingException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send email: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error occurred: " + e.getMessage());
        }
    }

    /**
     * Sends a task notification email.
     * POST /api/email/task-notification
     */
    @PostMapping("/task-notification")
    public ResponseEntity<String> sendTaskNotification(
            @RequestParam String to,
            @RequestParam String taskTitle,
            @RequestParam String message) {
        try {
            emailService.sendTaskNotification(to, taskTitle, message);
            return ResponseEntity.ok("Task notification sent successfully to " + to);
        } catch (MessagingException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send task notification: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error occurred: " + e.getMessage());
        }
    }

    /**
     * Sends a task completion notification email.
     * POST /api/email/task-completion
     */
    @PostMapping("/task-completion")
    public ResponseEntity<String> sendTaskCompletionNotification(
            @RequestParam String to,
            @RequestParam String taskTitle,
            @RequestParam int expGained) {
        try {
            emailService.sendTaskCompletionNotification(to, taskTitle, expGained);
            return ResponseEntity.ok("Task completion notification sent successfully to " + to);
        } catch (MessagingException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send task completion notification: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error occurred: " + e.getMessage());
        }
    }

    /**
     * Test endpoint to check if email service is working.
     * GET /api/email/test
     */
    @GetMapping("/test")
    public ResponseEntity<String> testEmailService() {
        return ResponseEntity.ok("Email service is running and ready to send emails.");
    }
}