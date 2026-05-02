package company.project.demo.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Project {
    private Integer id;
    
    @NotBlank(message = "Project name is required")
    private String name;
    
    private String description;
    private String deadline;
}