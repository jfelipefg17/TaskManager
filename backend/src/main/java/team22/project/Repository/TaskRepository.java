 package team22.project.Repository;

 import org.springframework.data.jpa.repository.JpaRepository;
 import org.springframework.data.jpa.repository.Query;
 import org.springframework.data.repository.query.Param;
 import org.springframework.stereotype.Repository;
 import team22.project.Model.Task;

 import java.time.LocalDate;
 import java.time.LocalDateTime;
 import java.util.List;

 /**
  * Repository interface for Task entity.
  * Extends JpaRepository for standard CRUD operations.
  */
 @Repository
 public interface TaskRepository extends JpaRepository<Task, Long> {
     
     /**
      * Finds tasks that are due on a specific date and not yet completed or canceled.
      * Checks both dueDate and dueAt fields.
      */
     @Query("SELECT t FROM Task t WHERE " +
            "(t.dueDate = :targetDate OR " +
            "(t.dueAt >= :startOfDay AND t.dueAt <= :endOfDay)) AND " +
            "t.status NOT IN ('DONE', 'CANCELED') AND " +
            "t.assigneeUserId IS NOT NULL AND " +
            "t.assigneeUserId != ''")
     List<Task> findTasksDueOnDate(@Param("targetDate") LocalDate targetDate,
                                   @Param("startOfDay") LocalDateTime startOfDay,
                                   @Param("endOfDay") LocalDateTime endOfDay);
     
     /**
      * Finds all tasks assigned to a specific user.
      */
     @Query("SELECT t FROM Task t WHERE t.assigneeUserId = :userId")
     List<Task> findByAssigneeUserId(@Param("userId") String userId);
     
     /**
      * Finds all overdue tasks that are not completed or canceled.
      */
     @Query("SELECT t FROM Task t WHERE " +
            "((t.dueDate < :currentDate) OR " +
            "(t.dueAt < :currentDateTime)) AND " +
            "t.status NOT IN ('DONE', 'CANCELED')")
     List<Task> findOverdueTasks(@Param("currentDate") LocalDate currentDate,
                                @Param("currentDateTime") LocalDateTime currentDateTime);
 }