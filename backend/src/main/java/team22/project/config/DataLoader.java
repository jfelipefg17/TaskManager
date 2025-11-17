package team22.project.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import team22.project.Model.Task;
import team22.project.Model.Subtask;
import team22.project.Repository.TaskRepository;
import team22.project.Repository.SubtaskRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Data loader component that initializes the database with example tasks and subtasks
 * when the application starts up. This helps demonstrate the functionality of the
 * task management system.
 */
@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private SubtaskRepository subtaskRepository;

    @Override
    public void run(String... args) throws Exception {
        // Only load data if the database is empty
        if (taskRepository.count() == 0) {
            loadExampleTasks();
        }
    }

    private void loadExampleTasks() {
        System.out.println("Loading example tasks and subtasks...");

        // Task 1: Web Development Project
        Task webDevTask = createTask(
            "Build Company Website",
            "Create a modern, responsive website for the company with user authentication and content management system",
            Task.Priority.HIGH,
            5,
            100,
            LocalDate.now().plusDays(30),
            LocalTime.of(17, 0),
            "john.doe"
        );
        webDevTask.addTag("development", "john.doe");
        webDevTask.addTag("frontend", "john.doe");
        webDevTask.addTag("backend", "john.doe");
        
        taskRepository.save(webDevTask);

        // Add subtasks for web development
        createAndSaveSubtask("Design wireframes and mockups", webDevTask, "john.doe", Subtask.Priority.HIGH, 3);
        createAndSaveSubtask("Set up development environment", webDevTask, "john.doe", Subtask.Priority.MEDIUM, 2);
        createAndSaveSubtask("Implement user authentication system", webDevTask, "john.doe", Subtask.Priority.HIGH, 4);
        createAndSaveSubtask("Create responsive homepage layout", webDevTask, "john.doe", Subtask.Priority.MEDIUM, 3);
        createAndSaveSubtask("Develop admin dashboard", webDevTask, "john.doe", Subtask.Priority.MEDIUM, 3);
        createAndSaveSubtask("Implement content management features", webDevTask, "john.doe", Subtask.Priority.HIGH, 4);
        createAndSaveSubtask("Add contact form and validation", webDevTask, "john.doe", Subtask.Priority.LOW, 2);
        createAndSaveSubtask("Optimize for mobile devices", webDevTask, "john.doe", Subtask.Priority.MEDIUM, 3);
        createAndSaveSubtask("Perform security testing", webDevTask, "john.doe", Subtask.Priority.HIGH, 3);
        createAndSaveSubtask("Deploy to production server", webDevTask, "john.doe", Subtask.Priority.MEDIUM, 2);

        // Task 2: Marketing Campaign
        Task marketingTask = createTask(
            "Launch Q4 Marketing Campaign",
            "Plan and execute a comprehensive marketing campaign for the holiday season to increase brand awareness and sales",
            Task.Priority.URGENT,
            4,
            80,
            LocalDate.now().plusDays(15),
            LocalTime.of(12, 0),
            "jane.smith"
        );
        marketingTask.addTag("marketing", "jane.smith");
        marketingTask.addTag("social-media", "jane.smith");
        marketingTask.addTag("campaign", "jane.smith");
        
        taskRepository.save(marketingTask);

        // Add subtasks for marketing campaign
        createAndSaveSubtask("Research target audience demographics", marketingTask, "jane.smith", Subtask.Priority.HIGH, 3);
        createAndSaveSubtask("Develop campaign messaging and themes", marketingTask, "jane.smith", Subtask.Priority.HIGH, 4);
        createAndSaveSubtask("Create social media content calendar", marketingTask, "jane.smith", Subtask.Priority.MEDIUM, 3);
        createAndSaveSubtask("Design promotional graphics and videos", marketingTask, "jane.smith", Subtask.Priority.MEDIUM, 4);
        createAndSaveSubtask("Set up email marketing automation", marketingTask, "jane.smith", Subtask.Priority.MEDIUM, 3);
        createAndSaveSubtask("Launch paid advertising campaigns", marketingTask, "jane.smith", Subtask.Priority.HIGH, 2);
        createAndSaveSubtask("Monitor and analyze campaign performance", marketingTask, "jane.smith", Subtask.Priority.HIGH, 2);

        // Task 3: Product Development
        Task productTask = createTask(
            "Develop Mobile App Feature",
            "Design and implement new photo sharing feature for the mobile application with advanced filters and editing tools",
            Task.Priority.MEDIUM,
            6,
            120,
            LocalDate.now().plusDays(45),
            LocalTime.of(18, 30),
            "mike.wilson"
        );
        productTask.addTag("mobile", "mike.wilson");
        productTask.addTag("ios", "mike.wilson");
        productTask.addTag("android", "mike.wilson");
        productTask.addTag("feature", "mike.wilson");
        
        taskRepository.save(productTask);

        // Add subtasks for product development
        createAndSaveSubtask("Conduct user research and interviews", productTask, "mike.wilson", Subtask.Priority.HIGH, 3);
        createAndSaveSubtask("Create user flow diagrams", productTask, "mike.wilson", Subtask.Priority.MEDIUM, 2);
        createAndSaveSubtask("Design UI mockups for photo editor", productTask, "mike.wilson", Subtask.Priority.MEDIUM, 4);
        createAndSaveSubtask("Implement camera integration", productTask, "mike.wilson", Subtask.Priority.HIGH, 4);
        createAndSaveSubtask("Develop photo filter algorithms", productTask, "mike.wilson", Subtask.Priority.HIGH, 5);
        createAndSaveSubtask("Add sharing functionality", productTask, "mike.wilson", Subtask.Priority.MEDIUM, 3);
        createAndSaveSubtask("Implement cloud storage integration", productTask, "mike.wilson", Subtask.Priority.MEDIUM, 3);
        createAndSaveSubtask("Create comprehensive test suite", productTask, "mike.wilson", Subtask.Priority.HIGH, 3);
        createAndSaveSubtask("Perform device compatibility testing", productTask, "mike.wilson", Subtask.Priority.MEDIUM, 4);

        // Task 4: Team Management
        Task teamTask = createTask(
            "Organize Team Building Event",
            "Plan and coordinate a company-wide team building event to improve collaboration and employee satisfaction",
            Task.Priority.LOW,
            3,
            60,
            LocalDate.now().plusDays(20),
            LocalTime.of(16, 0),
            "sarah.jones"
        );
        teamTask.addTag("hr", "sarah.jones");
        teamTask.addTag("team-building", "sarah.jones");
        teamTask.addTag("event", "sarah.jones");
        
        taskRepository.save(teamTask);

        // Add subtasks for team building
        createAndSaveSubtask("Survey employees for activity preferences", teamTask, "sarah.jones", Subtask.Priority.HIGH, 2);
        createAndSaveSubtask("Research and book event venue", teamTask, "sarah.jones", Subtask.Priority.HIGH, 3);
        createAndSaveSubtask("Plan team building activities and games", teamTask, "sarah.jones", Subtask.Priority.MEDIUM, 3);
        createAndSaveSubtask("Coordinate catering and refreshments", teamTask, "sarah.jones", Subtask.Priority.MEDIUM, 2);
        createAndSaveSubtask("Send invitations and track RSVPs", teamTask, "sarah.jones", Subtask.Priority.LOW, 1);
        createAndSaveSubtask("Prepare event materials and supplies", teamTask, "sarah.jones", Subtask.Priority.LOW, 2);

        // Task 5: Data Analysis Project (In Progress)
        Task dataTask = createTask(
            "Customer Behavior Analysis",
            "Analyze customer purchase patterns and behavior to identify trends and opportunities for business growth",
            Task.Priority.HIGH,
            5,
            90,
            LocalDate.now().plusDays(10),
            LocalTime.of(14, 0),
            "alex.chen"
        );
        dataTask.addTag("analytics", "alex.chen");
        dataTask.addTag("data-science", "alex.chen");
        dataTask.addTag("business-intelligence", "alex.chen");
        dataTask.start("alex.chen"); // Start this task
        
        taskRepository.save(dataTask);

        // Add subtasks for data analysis (some completed, some in progress)
        Subtask completedSubtask1 = createAndSaveSubtask("Collect and clean customer data", dataTask, "alex.chen", Subtask.Priority.HIGH, 3);
        completedSubtask1.complete("alex.chen");
        subtaskRepository.save(completedSubtask1);

        Subtask completedSubtask2 = createAndSaveSubtask("Set up data analysis environment", dataTask, "alex.chen", Subtask.Priority.MEDIUM, 2);
        completedSubtask2.complete("alex.chen");
        subtaskRepository.save(completedSubtask2);

        Subtask inProgressSubtask = createAndSaveSubtask("Perform statistical analysis", dataTask, "alex.chen", Subtask.Priority.HIGH, 4);
        inProgressSubtask.start("alex.chen");
        subtaskRepository.save(inProgressSubtask);

        createAndSaveSubtask("Create data visualizations", dataTask, "alex.chen", Subtask.Priority.MEDIUM, 3);
        createAndSaveSubtask("Identify key trends and patterns", dataTask, "alex.chen", Subtask.Priority.HIGH, 4);
        createAndSaveSubtask("Prepare executive summary report", dataTask, "alex.chen", Subtask.Priority.MEDIUM, 3);
        createAndSaveSubtask("Present findings to stakeholders", dataTask, "alex.chen", Subtask.Priority.HIGH, 2);

        // Task 6: Infrastructure Upgrade (Completed)
        Task infraTask = createTask(
            "Server Infrastructure Upgrade",
            "Upgrade company servers and network infrastructure to improve performance and security",
            Task.Priority.MEDIUM,
            7,
            150,
            LocalDate.now().minusDays(5), // Past due date
            LocalTime.of(20, 0),
            "tom.brown"
        );
        infraTask.addTag("infrastructure", "tom.brown");
        infraTask.addTag("security", "tom.brown");
        infraTask.addTag("networking", "tom.brown");
        infraTask.complete("tom.brown"); // Mark as completed
        
        taskRepository.save(infraTask);

        // Add subtasks for infrastructure upgrade (all completed)
        Subtask[] infraSubtasks = {
            createAndSaveSubtask("Audit current infrastructure", infraTask, "tom.brown", Subtask.Priority.HIGH, 3),
            createAndSaveSubtask("Design new network architecture", infraTask, "tom.brown", Subtask.Priority.HIGH, 4),
            createAndSaveSubtask("Purchase new server hardware", infraTask, "tom.brown", Subtask.Priority.MEDIUM, 2),
            createAndSaveSubtask("Install and configure new servers", infraTask, "tom.brown", Subtask.Priority.HIGH, 5),
            createAndSaveSubtask("Migrate data to new systems", infraTask, "tom.brown", Subtask.Priority.HIGH, 4),
            createAndSaveSubtask("Update security protocols", infraTask, "tom.brown", Subtask.Priority.HIGH, 3),
            createAndSaveSubtask("Test system performance", infraTask, "tom.brown", Subtask.Priority.MEDIUM, 3),
            createAndSaveSubtask("Train IT staff on new systems", infraTask, "tom.brown", Subtask.Priority.LOW, 2)
        };

        for (Subtask subtask : infraSubtasks) {
            subtask.complete("tom.brown");
            subtaskRepository.save(subtask);
        }

        // Task 7: Content Creation
        Task contentTask = createTask(
            "Create Educational Blog Series",
            "Write a comprehensive 10-part blog series about industry best practices and emerging technologies",
            Task.Priority.MEDIUM,
            4,
            70,
            LocalDate.now().plusDays(25),
            LocalTime.of(15, 30),
            "emma.davis"
        );
        contentTask.addTag("content", "emma.davis");
        contentTask.addTag("blog", "emma.davis");
        contentTask.addTag("education", "emma.davis");
        
        taskRepository.save(contentTask);

        // Add subtasks for content creation
        createAndSaveSubtask("Research industry trends and topics", contentTask, "emma.davis", Subtask.Priority.HIGH, 3);
        createAndSaveSubtask("Create content calendar and outline", contentTask, "emma.davis", Subtask.Priority.MEDIUM, 2);
        createAndSaveSubtask("Write blog post 1: Introduction to Best Practices", contentTask, "emma.davis", Subtask.Priority.MEDIUM, 2);
        createAndSaveSubtask("Write blog post 2: Emerging Technologies Overview", contentTask, "emma.davis", Subtask.Priority.MEDIUM, 2);
        createAndSaveSubtask("Write blog post 3: Implementation Strategies", contentTask, "emma.davis", Subtask.Priority.MEDIUM, 2);
        createAndSaveSubtask("Create supporting graphics and infographics", contentTask, "emma.davis", Subtask.Priority.LOW, 3);
        createAndSaveSubtask("Review and edit all content", contentTask, "emma.davis", Subtask.Priority.HIGH, 3);
        createAndSaveSubtask("Schedule social media promotion", contentTask, "emma.davis", Subtask.Priority.LOW, 1);

        System.out.println("Successfully loaded " + taskRepository.count() + " example tasks with subtasks!");
    }

    private Task createTask(String title, String description, Task.Priority priority, int difficulty, 
                           int exp, LocalDate dueDate, LocalTime dueTime, String creatorUserId) {
        Task task = Task.createNew(title, creatorUserId);
        task.setDescription(description);
        task.setPriority(priority);
        task.setDifficulty(difficulty);
        task.setExp(exp);
        task.setDueDate(dueDate);
        task.setDueTime(dueTime);
        task.setDueAt(LocalDateTime.of(dueDate, dueTime));
        task.setAssigneeUserId(creatorUserId);
        return task;
    }

    private Subtask createAndSaveSubtask(String title, Task parentTask, String creatorUserId, 
                                        Subtask.Priority priority, int estimatedEffort) {
        Subtask subtask = Subtask.createNew(title, parentTask, creatorUserId);
        subtask.setPriority(priority);
        subtask.setEstimatedEffort(estimatedEffort);
        subtask = subtaskRepository.save(subtask);
        
        // Add to parent task's subtasks list
        parentTask.addSubtask(title, creatorUserId);
        
        return subtask;
    }
}