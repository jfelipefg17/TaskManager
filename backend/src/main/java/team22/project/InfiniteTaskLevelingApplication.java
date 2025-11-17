package team22.project;


import org.springframework.boot.SpringApplication; // The main class used to launch a Spring application
import org.springframework.boot.autoconfigure.SpringBootApplication; // The core Spring Boot annotation
import org.springframework.scheduling.annotation.EnableScheduling; // Enables task scheduling

/**
 * Main Application Class: InfiniteTaskLevelingApplication
 *
 * This class serves two primary roles:
 * 1. It acts as the container for the main() method, making it executable.
 * 2. It holds the @SpringBootApplication annotation, configuring the entire application.
 *
 * CONNECTION: This file connects the compiled code to the Spring Boot framework
 * and starts the embedded server (like Tomcat, by default), allowing all
 * other components (Controllers, Services, Repositories, Filters, etc.)
 * to be discovered, initialized, and run.
 */
@SpringBootApplication
@EnableScheduling  // Enables support for scheduled tasks
public class InfiniteTaskLevelingApplication {

	/**
	 * Main Method (Entry Point)
	 *
	 * This is the standard Java entry point called when the compiled JAR/WAR is executed.
	 *
	 * @param args Command-line arguments passed to the application.
	 */
	public static void main(String[] args) {
		// This static method delegates control to the SpringApplication class,
		// instructing it to initialize and run the application, using
		// 'InfiniteTaskLevelingApplication.class' as the primary configuration source.
		SpringApplication.run(InfiniteTaskLevelingApplication.class, args);
	}

}