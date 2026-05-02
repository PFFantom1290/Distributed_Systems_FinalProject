package company.project.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import company.project.demo.model.Project;
import company.project.demo.model.Task;
import company.project.demo.model.TaskStatus;
import company.project.demo.model.TeamMember;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // --- PROJECT TESTS ---

    @Test
    void shouldCreateProjectSuccessfully() throws Exception {
        Project project = new Project(null, "Final Project", "Dist. Systems", "2026-06-01");

        mockMvc.perform(post("/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(project)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Final Project"));
    }

    @Test
    void shouldReturn400WhenProjectNameIsBlank() throws Exception {
        Project invalidProject = new Project(null, "", "No Name", "2026");

        mockMvc.perform(post("/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidProject)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Project name is required"));
    }

    // --- MEMBER & TASK RELATIONSHIP TESTS ---

    @Test
    void shouldHandleFullWorkflowWithRelationships() throws Exception {
        // 1. Create a Project
        Project project = new Project(null, "IT Startup", "New company", "2027");
        mockMvc.perform(post("/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(project)))
                .andExpect(status().isCreated());

        // 2. Create a Member
        TeamMember member = new TeamMember(null, "Ivan", "Lead Developer", "ivan@example.com");
        mockMvc.perform(post("/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(member)))
                .andExpect(status().isCreated());

        // 3. Create a Task (Corrected: 6 arguments to match Task.java)
        // Args: id, title, description, status, projectId, assigneeId
        Task task = new Task(null, "Write Code", "Impl. REST API", TaskStatus.TODO, 1, 1);
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(1))
                .andExpect(jsonPath("$.assigneeId").value(1));
    }

    @Test
    void shouldReturn404WhenAssigningTaskToNonExistentMember() throws Exception {
        // Create project first so task can be initiated
        Project p = new Project(null, "P1", "D1", "2026");
        mockMvc.perform(post("/projects").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(p)));

        // Try to create task with Member ID 999
        Task task = new Task(null, "Task", "Desc", TaskStatus.TODO, 1, 999);
        
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cannot assign task: Member 999 does not exist."));
    }

    @Test
    void shouldUpdateTaskStatusViaPatch() throws Exception {
        // Setup: Create Project and Task
        mockMvc.perform(post("/projects").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new Project(null, "P", "D", "2026"))));
        mockMvc.perform(post("/tasks").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new Task(null, "T", "D", TaskStatus.TODO, 1, null))));

        // Test: Patch status
        mockMvc.perform(patch("/tasks/1/status")
                .param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }
}