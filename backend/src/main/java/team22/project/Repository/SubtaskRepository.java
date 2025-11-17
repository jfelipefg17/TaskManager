package team22.project.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team22.project.Model.Subtask;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Subtask entity.
 * Extends JpaRepository for standard CRUD operations and provides custom queries.
 */
@Repository
public interface SubtaskRepository extends JpaRepository<Subtask, Long> {
    
    /**
     * Finds all subtasks for a specific parent task.
     */
    @Query("SELECT s FROM Subtask s WHERE s.parentTask.id = :taskId ORDER BY s.sortOrder ASC, s.createdAt ASC")
    List<Subtask> findByParentTaskId(@Param("taskId") Long taskId);
    
    /**
     * Finds subtasks by status for a specific parent task.
     */
    @Query("SELECT s FROM Subtask s WHERE s.parentTask.id = :taskId AND s.status = :status ORDER BY s.sortOrder ASC")
    List<Subtask> findByParentTaskIdAndStatus(@Param("taskId") Long taskId, @Param("status") Subtask.Status status);
    
    /**
     * Finds all subtasks assigned to a specific user.
     */
    @Query("SELECT s FROM Subtask s WHERE s.assigneeUserId = :userId ORDER BY s.parentTask.id, s.sortOrder ASC")
    List<Subtask> findByAssigneeUserId(@Param("userId") String userId);
    
    /**
     * Finds subtasks assigned to a user with a specific status.
     */
    @Query("SELECT s FROM Subtask s WHERE s.assigneeUserId = :userId AND s.status = :status ORDER BY s.parentTask.id, s.sortOrder ASC")
    List<Subtask> findByAssigneeUserIdAndStatus(@Param("userId") String userId, @Param("status") Subtask.Status status);
    
    /**
     * Counts completed subtasks for a specific parent task.
     */
    @Query("SELECT COUNT(s) FROM Subtask s WHERE s.parentTask.id = :taskId AND s.status = 'DONE'")
    int countCompletedByParentTaskId(@Param("taskId") Long taskId);
    
    /**
     * Counts total subtasks for a specific parent task.
     */
    @Query("SELECT COUNT(s) FROM Subtask s WHERE s.parentTask.id = :taskId")
    int countByParentTaskId(@Param("taskId") Long taskId);
    
    /**
     * Finds subtasks created by a specific user.
     */
    @Query("SELECT s FROM Subtask s WHERE s.creatorUserId = :userId ORDER BY s.createdAt DESC")
    List<Subtask> findByCreatorUserId(@Param("userId") String userId);
    
    /**
     * Finds subtasks that were updated recently.
     */
    @Query("SELECT s FROM Subtask s WHERE s.updatedAt >= :since ORDER BY s.updatedAt DESC")
    List<Subtask> findRecentlyUpdated(@Param("since") LocalDateTime since);
    
    /**
     * Finds subtasks with high priority that are not completed.
     */
    @Query("SELECT s FROM Subtask s WHERE s.priority = 'HIGH' AND s.status != 'DONE' AND s.status != 'CANCELED' ORDER BY s.createdAt ASC")
    List<Subtask> findHighPriorityIncomplete();
    
    /**
     * Finds the maximum sort order for subtasks in a specific parent task.
     */
    @Query("SELECT COALESCE(MAX(s.sortOrder), 0) FROM Subtask s WHERE s.parentTask.id = :taskId")
    int findMaxSortOrderByParentTaskId(@Param("taskId") Long taskId);
    
    /**
     * Finds subtasks that are in progress and assigned to a specific user.
     */
    @Query("SELECT s FROM Subtask s WHERE s.assigneeUserId = :userId AND s.status = 'IN_PROGRESS' ORDER BY s.updatedAt DESC")
    List<Subtask> findInProgressByAssigneeUserId(@Param("userId") String userId);
}