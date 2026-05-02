package company.project.demo.model;
 
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
 
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {
 
    private Integer id;
 
    @NotBlank(message = "Task title is required")
    private String title;
 
    private String description;
 
    private TaskStatus status = TaskStatus.TODO;
 
    @NotNull(message = "Project ID is required")
    private Integer projectId;
 
    private Integer assigneeId; // null → unassigned
}
 
