package company.project.demo.controller;

import company.project.demo.model.PagedResponse;
import company.project.demo.model.Task;
import company.project.demo.model.TeamMember;
import company.project.demo.service.WorkPulseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/members")
public class MemberController {

    private final WorkPulseService service;

    public MemberController(WorkPulseService service) {
        this.service = service;
    }

    // ── List all members (paginated, optional role filter) ────────────────────
    // GET /members?role=Developer&page=0&size=10
    @GetMapping
    public PagedResponse<TeamMember> getAllMembers(
            @RequestParam(required = false)    String role,
            @RequestParam(defaultValue = "0")  int    page,
            @RequestParam(defaultValue = "10") int    size) {
        return service.getAllMembers(role, page, size);
    }

    // ── Get one member ────────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public TeamMember getMember(@PathVariable Integer id) {
        return service.getMember(id);
    }

    // ── Create member ─────────────────────────────────────────────────────────
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TeamMember createMember(@Valid @RequestBody TeamMember member) {
        return service.createMember(member);
    }

    // ── Update member (partial patch semantics) ───────────────────────────────
    @PutMapping("/{id}")
    public TeamMember updateMember(@PathVariable Integer id,
                                   @RequestBody TeamMember patch) {
        return service.updateMember(id, patch);
    }

    // ── Delete member (clears assignee on their tasks) ────────────────────────
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMember(@PathVariable Integer id) {
        service.deleteMember(id);
    }

    // ── Tasks assigned to this member ─────────────────────────────────────────
    // GET /members/{id}/tasks
    @GetMapping("/{id}/tasks")
    public List<Task> getMemberTasks(@PathVariable Integer id) {
        return service.getTasksForMember(id);
    }
}