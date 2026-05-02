package company.project.demo.controller;

import company.project.demo.model.Task;
import company.project.demo.model.TaskStatus;
import company.project.demo.service.WorkPulseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final WorkPulseService service;

    public TaskController(WorkPulseService service) {
        this.service = service;
    }

    // ── Get a single task ─────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public Task getTask(@PathVariable Integer id) {
        return service.getTask(id);
    }

    // ── Create task ───────────────────────────────────────────────────────────
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task createTask(@Valid @RequestBody Task task) {
        return service.createTask(task);
    }

    // ── Full update (title, description, status, assignee) ────────────────────
    // PUT /tasks/{id}
    @PutMapping("/{id}")
    public Task updateTask(@PathVariable Integer id,
                           @RequestBody Task patch) {
        return service.updateTask(id, patch);
    }

    // ── Shortcut: change only status ─────────────────────────────────────────
    // PATCH /tasks/{id}/status?status=IN_PROGRESS
    @PatchMapping("/{id}/status")
    public Task updateTaskStatus(@PathVariable Integer id,
                                 @RequestParam TaskStatus status) {
        return service.updateTaskStatus(id, status);
    }

    // ── Assign or unassign a member ───────────────────────────────────────────
    // PATCH /tasks/{id}/assign
    // Body: { "memberId": 3 }   — or — { "memberId": null } to unassign
    @PatchMapping("/{id}/assign")
    public Task assignTask(@PathVariable Integer id,
                           @RequestBody Map<String, Integer> body) {
        Integer memberId = body.get("memberId"); // null is allowed (unassign)
        return service.assignTask(id, memberId);
    }

    // ── Delete task ───────────────────────────────────────────────────────────
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Integer id) {
        service.deleteTask(id);
    }
}