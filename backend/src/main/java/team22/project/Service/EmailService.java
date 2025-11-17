package team22.project.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import team22.project.DTO.EmailDto;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * Service class for handling email operations.
 * Provides functionality to send emails using JavaMailSender.
 */
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    /**
     * Sends a simple text email.
     */
    public void sendSimpleEmail(EmailDto emailDto) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(emailDto.getTo());
        message.setSubject(emailDto.getSubject());
        message.setText(emailDto.getBody());
        
        mailSender.send(message);
    }

    /**
     * Sends an HTML email.
     */
    public void sendHtmlEmail(EmailDto emailDto) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        
        helper.setTo(emailDto.getTo());
        helper.setSubject(emailDto.getSubject());
        helper.setText(emailDto.getBody(), emailDto.isHtml());
        
        mailSender.send(message);
    }

    /**
     * Sends an email based on the type (HTML or text).
     */
    public void sendEmail(EmailDto emailDto) throws MessagingException {
        if (emailDto.isHtml()) {
            sendHtmlEmail(emailDto);
        } else {
            sendSimpleEmail(emailDto);
        }
    }

    /**
     * Sends a task notification email to a user.
     */
    public void sendTaskNotification(String to, String taskTitle, String message) throws MessagingException {
        EmailDto emailDto = new EmailDto();
        emailDto.setTo(to);
        emailDto.setSubject("Task Notification: " + taskTitle);
        emailDto.setBody(message);
        emailDto.setHtml(false);
        
        sendEmail(emailDto);
    }

    /**
     * Sends a task completion notification email.
     */
    public void sendTaskCompletionNotification(String to, String taskTitle, int expGained) throws MessagingException {
        String message = String.format(
            "Congratulations! You have completed the task: %s\n\n" +
            "Experience gained: %d EXP\n\n" +
            "Keep up the great work!\n\n" +
            "Best regards,\n" +
            "Infinite Task Leveling Team",
            taskTitle, expGained
        );
        
        sendTaskNotification(to, taskTitle, message);
    }
}