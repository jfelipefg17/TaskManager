 package team22.project.Controller;

 import org.springframework.http.HttpStatus;
 import org.springframework.http.ResponseEntity;
 import org.springframework.security.access.prepost.PreAuthorize;
 import org.springframework.web.bind.annotation.*;
 import team22.project.DTO.TaskDto;
 import team22.project.Service.TaskService;
 import java.util.List;

 /**
  * Controller for handling Task-related HTTP requests.
  * Provides endpoints for CRUD operations on Tasks.
  * All endpoints are secured with JWT authentication via SecurityConfig.
  * Uses TaskService for business logic.
  */
 @RestController
 @RequestMapping("/api/tasks")
 public class TaskController {

     private final TaskService taskService;

     /**
      * Constructor to inject TaskService.
      */
     public TaskController(TaskService taskService) {
         this.taskService = taskService;
     }

    /**
     * Creates a new Task.
     * @param taskDto The Task data from the request body.
     * @return The created TaskDto with HTTP 201 status.
     */
    @PostMapping
    // @PreAuthorize("hasRole('USER')")  // Temporarily disabled for testing
    public ResponseEntity<TaskDto> createTask(@RequestBody TaskDto taskDto) {
        TaskDto createdTask = taskService.createTask(taskDto);
        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
    }

    /**
     * Retrieves all Tasks.
     * @return List of all TaskDtos with HTTP 200 status.
     */
    @GetMapping
    // @PreAuthorize("hasRole('USER')")  // Temporarily disabled for testing
    public ResponseEntity<List<TaskDto>> getAllTasks() {
        List<TaskDto> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }     /**
      * Retrieves a Task by ID.
      * @param id The ID of the Task.
      * @return The TaskDto with HTTP 200 status.
      */
     @GetMapping("/{id}")
     // @PreAuthorize("hasRole('USER')")  // Temporarily disabled for testing
     public ResponseEntity<TaskDto> getTaskById(@PathVariable Long id) {
         TaskDto task = taskService.getTaskById(id);
         return ResponseEntity.ok(task);
     }

     /**
      * Updates an existing Task.
      * @param id The ID of the Task to update.
      * @param taskDto The updated Task data.
      * @return The updated TaskDto with HTTP 200 status.
      */
     @PutMapping("/{id}")
     // @PreAuthorize("hasRole('USER')")  // Temporarily disabled for testing
     public ResponseEntity<TaskDto> updateTask(@PathVariable Long id, @RequestBody TaskDto taskDto) {
         TaskDto updatedTask = taskService.updateTask(id, taskDto);
         return ResponseEntity.ok(updatedTask);
     }

     /**
      * Deletes a Task by ID.
      * @param id The ID of the Task to delete.
      * @return HTTP 204 status (no content).
      */
     @DeleteMapping("/{id}")
     // @PreAuthorize("hasRole('USER')")  // Temporarily disabled for testing
     public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
         taskService.deleteTask(id);
         return ResponseEntity.noContent().build();
     }

     // ======== Subtask Integration Endpoints ========

     /**
      * Gets a task with its subtask information.
      * @param id The ID of the Task.
      * @return The TaskWithSubtasksDto with HTTP 200 status.
      */
     @GetMapping("/{id}/with-subtasks")
     public ResponseEntity<TaskService.TaskWithSubtasksDto> getTaskWithSubtasksInfo(@PathVariable Long id) {
         try {
             TaskService.TaskWithSubtasksDto taskWithSubtasks = taskService.getTaskWithSubtasksInfo(id);
             return ResponseEntity.ok(taskWithSubtasks);
         } catch (Exception e) {
             return ResponseEntity.notFound().build();
         }
     }

     /**
      * Gets all tasks with their subtask information.
      * @return List of TaskWithSubtasksDto with HTTP 200 status.
      */
     @GetMapping("/with-subtasks")
     public ResponseEntity<List<TaskService.TaskWithSubtasksDto>> getAllTasksWithSubtasksInfo() {
         try {
             List<TaskService.TaskWithSubtasksDto> tasksWithSubtasks = taskService.getAllTasksWithSubtasksInfo();
             return ResponseEntity.ok(tasksWithSubtasks);
         } catch (Exception e) {
             return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
         }
     }

     /**
      * Gets the completion percentage of subtasks for a task.
      * @param id The ID of the Task.
      * @return The completion percentage with HTTP 200 status.
      */
     @GetMapping("/{id}/subtask-completion")
     public ResponseEntity<Double> getSubtaskCompletionPercentage(@PathVariable Long id) {
         try {
             double completionPercentage = taskService.getSubtaskCompletionPercentage(id);
             return ResponseEntity.ok(completionPercentage);
         } catch (Exception e) {
             return ResponseEntity.notFound().build();
         }
     }

     /**
      * Checks if a task has any subtasks.
      * @param id The ID of the Task.
      * @return Boolean indicating if task has subtasks with HTTP 200 status.
      */
     @GetMapping("/{id}/has-subtasks")
     public ResponseEntity<Boolean> hasSubtasks(@PathVariable Long id) {
         try {
             boolean hasSubtasks = taskService.hasSubtasks(id);
             return ResponseEntity.ok(hasSubtasks);
         } catch (Exception e) {
             return ResponseEntity.notFound().build();
         }
     }

     /**
      * Gets the count of subtasks for a task.
      * @param id The ID of the Task.
      * @return The subtask count with HTTP 200 status.
      */
     @GetMapping("/{id}/subtask-count")
     public ResponseEntity<Integer> getSubtaskCount(@PathVariable Long id) {
         try {
             int subtaskCount = taskService.getSubtaskCount(id);
             return ResponseEntity.ok(subtaskCount);
         } catch (Exception e) {
             return ResponseEntity.notFound().build();
         }
     }
 }
