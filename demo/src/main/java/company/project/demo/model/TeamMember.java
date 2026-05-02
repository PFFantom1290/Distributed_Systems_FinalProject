package company.project.demo.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamMember {
    private Integer id;
    
    @NotBlank(message = "Member name is required")
    private String name;
    
    private String role;
    private String email;
}