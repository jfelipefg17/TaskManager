package team22.project.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;

/**
 * Request DTO for creating a new team.
 */
public class CreateTeamRequest {
    
    @NotBlank(message = "Team name is required")
    @Size(min = 3, max = 50, message = "Team name must be between 3 and 50 characters")
    private String name;
    
    @NotBlank(message = "Display name is required")
    @Size(max = 100, message = "Display name must not exceed 100 characters")
    private String displayName;
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
    
    private String visibility = "PRIVATE"; // Default to PRIVATE
    
    @Min(value = 1, message = "Max members must be at least 1")
    private Integer maxMembers;

    // Default constructor
    public CreateTeamRequest() {}

    // Constructor
    public CreateTeamRequest(String name, String displayName, String description, String visibility, Integer maxMembers) {
        this.name = name;
        this.displayName = displayName;
        this.description = description;
        this.visibility = visibility;
        this.maxMembers = maxMembers;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }

    public Integer getMaxMembers() { return maxMembers; }
    public void setMaxMembers(Integer maxMembers) { this.maxMembers = maxMembers; }
}