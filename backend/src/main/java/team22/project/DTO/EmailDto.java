package team22.project.DTO;

/**
 * Data Transfer Object for Email requests.
 * Used to transfer email data from frontend to backend.
 */
public class EmailDto {
    private String to;
    private String subject;
    private String body;
    private boolean isHtml;

    /**
     * Default constructor.
     */
    public EmailDto() {
    }

    /**
     * Parameterized constructor.
     */
    public EmailDto(String to, String subject, String body, boolean isHtml) {
        this.to = to;
        this.subject = subject;
        this.body = body;
        this.isHtml = isHtml;
    }

    // Getters and Setters
    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public boolean isHtml() {
        return isHtml;
    }

    public void setHtml(boolean html) {
        isHtml = html;
    }
}