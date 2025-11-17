package team22.project.DTO;


public class TaskResponseDto {
private Long id;
private String title;
private boolean done;
private String dueDate; // YYYY-MM-DD or null
private String dueTime; // HH:mm:ss or null
private Integer difficulty; // task difficulty level
private Integer exp; // experience points  
private Long entityyId; // associated entity ID


public Long getId() { return id; }
public void setId(Long id) { this.id = id; }


public String getTitle() { return title; }
public void setTitle(String title) { this.title = title; }


public boolean isDone() { return done; }
public void setDone(boolean done) { this.done = done; }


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