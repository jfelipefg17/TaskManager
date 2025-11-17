package team22.project.DTO;


import jakarta.validation.constraints.NotBlank;


public class TaskRequestDto {
@NotBlank
private String title;
private Boolean done; // optional
private String dueDate; // ISO: YYYY-MM-DD (optional)
private String dueTime; // ISO: HH:mm or HH:mm:ss (optional)
private Integer difficulty; // task difficulty level (optional)
private Integer exp; // experience points (optional)
private Long entityyId; // associated entity ID (optional)


public String getTitle() { return title; }
public void setTitle(String title) { this.title = title; }


public Boolean getDone() { return done; }
public void setDone(Boolean done) { this.done = done; }


public String getDueDate() { return dueDate; }
public void setDueDate(String dueDate) { this.dueDate = dueDate; }


public String getDueTime() { return dueTime; }
public void setDueTime(String dueTime) { this.dueTime = dueTime; }

public Integer getDifficulty() { return difficulty; }
public void setDifficulty(Integer difficulty) { this.difficulty = difficulty; }

public Integer getExp() { return exp; }
public void setExp(Integer exp) { this.exp = exp; }

public Long getEntityyId() { return entityyId; }
public void setEntityyId(Long entityyId) { this.entityyId = entityyId; }
}