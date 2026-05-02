package company.project.demo.controller;

import company.project.demo.model.PagedResponse;
import company.project.demo.model.Project;
import company.project.demo.model.Task;
import company.project.demo.model.TaskStatus;
import company.project.demo.service.WorkPulseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    private final WorkPulseService service;

    public ProjectController(WorkPulseService service) {
        this.service = service;
    }

    // ── List all projects (paginated) ─────────────────────────────────────────
    // GET /projects?page=0&size=10
    @GetMapping
    public PagedResponse<Project> getAllProjects(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getAllProjects(page, size);
    }

    // ── Get one project ───────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public Project getProject(@PathVariable Integer id) {
        return service.getProject(id);
    }

    // ── Create project ────────────────────────────────────────────────────────
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Project createProject(@Valid @RequestBody Project project) {
        return service.createProject(project);
    }

    // ── Update project (partial patch semantics) ──────────────────────────────
    // PUT /projects/{id}
    @PutMapping("/{id}")
    public Project updateProject(@PathVariable Integer id,
                                 @RequestBody Project patch) {
        return service.updateProject(id, patch);
    }

    // ── Delete project (cascades to its tasks) ────────────────────────────────
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProject(@PathVariable Integer id) {
        service.deleteProject(id);
    }

    // ── Get tasks for a project (paginated + optional status filter) ──────────
    // GET /projects/{id}/tasks?status=IN_PROGRESS&page=0&size=10
    @GetMapping("/{id}/tasks")
    public PagedResponse<Task> getProjectTasks(
            @PathVariable Integer id,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getTasksForProject(id, status, page, size);
    }
}