 package team22.project.DTO;

 import java.time.LocalDate;
 import java.time.LocalTime;

 /**
  * Data Transfer Object for Task.
  * Used to transfer Task data between layers.
  */
 public class TaskDto {
     private Long id;
     private String title;
     private boolean done;
     private LocalDate dueDate;
     private LocalTime dueTime;
     private Integer difficulty;
     private Integer exp;
     private Integer entityyId;
     private String description;

     /**
      * Default constructor.
      */
     public TaskDto() {
     }

     /**
      * Parameterized constructor.
      */
     public TaskDto(Long id, String title, boolean done, LocalDate dueDate, LocalTime dueTime, 
                    Integer difficulty, Integer exp, Integer entityyId, String description) {
         this.id = id;
         this.title = title;
         this.done = done;
         this.dueDate = dueDate;
         this.dueTime = dueTime;
         this.difficulty = difficulty;
         this.exp = exp;
         this.entityyId = entityyId;
         this.description = description;
     }

     // Getters and Setters
     public Long getId() { return id; }
     public void setId(Long id) { this.id = id; }

     public String getTitle() { return title; }
     public void setTitle(String title) { this.title = title; }

     public boolean isDone() { return done; }
     public void setDone(boolean done) { this.done = done; }

     public LocalDate getDueDate() { return dueDate; }
     public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

     public LocalTime getDueTime() { return dueTime; }
     public void setDueTime(LocalTime dueTime) { this.dueTime = dueTime; }

     public Integer getDifficulty() { return difficulty; }
     public void setDifficulty(Integer difficulty) { this.difficulty = difficulty; }

     public Integer getExp() { return exp; }
     public void setExp(Integer exp) { this.exp = exp; }

     public Integer getEntityyId() { return entityyId; }
     public void setEntityyId(Integer entityyId) { this.entityyId = entityyId; }

     public String getDescription() { return description; }
     public void setDescription(String description) { this.description = description; }
 }