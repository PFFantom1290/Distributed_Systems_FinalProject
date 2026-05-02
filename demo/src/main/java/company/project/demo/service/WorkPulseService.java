package company.project.demo.service;

import company.project.demo.exception.ResourceNotFoundException;
import company.project.demo.model.PagedResponse;
import company.project.demo.model.Project;
import company.project.demo.model.Task;
import company.project.demo.model.TaskStatus;
import company.project.demo.model.TeamMember;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class WorkPulseService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WorkPulseService.class);


    // ── Thread-safe in-memory stores ──────────────────────────────────────────
    private final Map<Integer, Project>    projects = new ConcurrentHashMap<>();
    private final Map<Integer, TeamMember> members  = new ConcurrentHashMap<>();
    private final Map<Integer, Task>       tasks    = new ConcurrentHashMap<>();

    // ── ID generators ─────────────────────────────────────────────────────────
    private final AtomicInteger projectIdGen = new AtomicInteger(1);
    private final AtomicInteger memberIdGen  = new AtomicInteger(1);
    private final AtomicInteger taskIdGen    = new AtomicInteger(1);

    // ══════════════════════════════════════════════════════════════════════════
    //  PROJECT
    // ══════════════════════════════════════════════════════════════════════════

    public Project createProject(Project project) {
        project.setId(projectIdGen.getAndIncrement());
        projects.put(project.getId(), project);
        log.info("Created project id={} name='{}'", project.getId(), project.getName());
        return project;
    }

    /**
     * Returns a paginated slice of all projects.
     *
     * @param page zero-based page index
     * @param size number of items per page
     */
    public PagedResponse<Project> getAllProjects(int page, int size) {
        List<Project> all = new ArrayList<>(projects.values());
        return paginate(all, page, size);
    }

    public Project getProject(Integer id) {
        Project p = projects.get(id);
        if (p == null) throw new ResourceNotFoundException("Project " + id + " not found");
        return p;
    }

    public Project updateProject(Integer id, Project patch) {
        Project existing = getProject(id);
        if (patch.getName()        != null) existing.setName(patch.getName());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getDeadline()    != null) existing.setDeadline(patch.getDeadline());
        return existing;
    }

    public void deleteProject(Integer id) {
        if (projects.remove(id) == null)
            throw new ResourceNotFoundException("Project " + id + " not found");
        // Cascade: remove all tasks that belong to this project
        tasks.values().removeIf(t -> t.getProjectId().equals(id));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  TEAM MEMBER
    // ══════════════════════════════════════════════════════════════════════════

    public TeamMember createMember(TeamMember member) {
        member.setId(memberIdGen.getAndIncrement());
        members.put(member.getId(), member);
        log.info("Created member id={} name='{}'", member.getId(), member.getName());
        return member;
    }

    /**
     * Returns a paginated list of all team members, optionally filtered by role.
     */
    public PagedResponse<TeamMember> getAllMembers(String role, int page, int size) {
        List<TeamMember> all = new ArrayList<>(members.values());
        if (role != null && !role.isBlank()) {
            all = all.stream()
                    .filter(m -> role.equalsIgnoreCase(m.getRole()))
                    .collect(Collectors.toList());
        }
        return paginate(all, page, size);
    }

    public TeamMember getMember(Integer id) {
        TeamMember m = members.get(id);
        if (m == null) throw new ResourceNotFoundException("Member " + id + " not found");
        return m;
    }

    public TeamMember updateMember(Integer id, TeamMember patch) {
        TeamMember existing = getMember(id);
        if (patch.getName()  != null) existing.setName(patch.getName());
        if (patch.getRole()  != null) existing.setRole(patch.getRole());
        if (patch.getEmail() != null) existing.setEmail(patch.getEmail());
        return existing;
    }

    public void deleteMember(Integer id) {
        if (members.remove(id) == null)
            throw new ResourceNotFoundException("Member " + id + " not found");
        // Unassign this member from any tasks they own
        tasks.values().stream()
                .filter(t -> id.equals(t.getAssigneeId()))
                .forEach(t -> t.setAssigneeId(null));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  TASK
    // ══════════════════════════════════════════════════════════════════════════

    public Task createTask(Task task) {
        if (!projects.containsKey(task.getProjectId()))
            throw new ResourceNotFoundException(
                    "Cannot create task: Project " + task.getProjectId() + " does not exist.");

        if (task.getAssigneeId() != null && !members.containsKey(task.getAssigneeId()))
            throw new ResourceNotFoundException(
                    "Cannot assign task: Member " + task.getAssigneeId() + " does not exist.");

        task.setId(taskIdGen.getAndIncrement());
        if (task.getStatus() == null) task.setStatus(TaskStatus.TODO);
        tasks.put(task.getId(), task);
        log.info("Created task id={} title='{}' projectId={} assigneeId={}",
        task.getId(), task.getTitle(), task.getProjectId(), task.getAssigneeId());
        return task;
    }

    public Task getTask(Integer id) {
        Task t = tasks.get(id);
        if (t == null) throw new ResourceNotFoundException("Task " + id + " not found");
        return t;
    }

    /**
     * Full replace of a task (title, description, status, assignee).
     * projectId is immutable after creation.
     */
    public Task updateTask(Integer id, Task patch) {
        Task existing = getTask(id);

        if (patch.getTitle()       != null) existing.setTitle(patch.getTitle());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getStatus()      != null) existing.setStatus(patch.getStatus());

        if (patch.getAssigneeId() != null) {
            if (!members.containsKey(patch.getAssigneeId()))
                throw new ResourceNotFoundException(
                        "Cannot assign task: Member " + patch.getAssigneeId() + " does not exist.");
            existing.setAssigneeId(patch.getAssigneeId());
        }
        return existing;
    }

    public Task updateTaskStatus(Integer id, TaskStatus newStatus) {
        Task task = getTask(id);
        task.setStatus(newStatus);
        return task;
    }

    /**
     * Assigns or unassigns a member to a task.
     *
     * @param taskId   target task
     * @param memberId member to assign, or {@code null} to clear the assignee
     */
    public Task assignTask(Integer taskId, Integer memberId) {
        Task task = getTask(taskId);
        if (memberId != null && !members.containsKey(memberId))
            throw new ResourceNotFoundException("Member " + memberId + " not found");
        task.setAssigneeId(memberId);
        return task;
    }

    public void deleteTask(Integer id) {
        if (tasks.remove(id) == null)
            throw new ResourceNotFoundException("Task " + id + " not found");
    }

    /**
     * Returns a paginated list of tasks for a project, with optional status filter.
     */
    public PagedResponse<Task> getTasksForProject(Integer projectId, TaskStatus status,
                                                   int page, int size) {
        getProject(projectId); // validate project exists

        List<Task> filtered = tasks.values().stream()
                .filter(t -> t.getProjectId().equals(projectId))
                .filter(t -> status == null || t.getStatus() == status)
                .collect(Collectors.toList());

        return paginate(filtered, page, size);
    }

    /**
     * Returns all tasks assigned to a specific member.
     */
    public List<Task> getTasksForMember(Integer memberId) {
        getMember(memberId); // validate member exists
        return tasks.values().stream()
                .filter(t -> memberId.equals(t.getAssigneeId()))
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    private <T> PagedResponse<T> paginate(List<T> all, int page, int size) {
        if (size <= 0) size = 10;
        if (page < 0)  page = 0;
        long total = all.size();
        int  from  = Math.min(page * size, (int) total);
        int  to    = Math.min(from + size, (int) total);
        return new PagedResponse<>(all.subList(from, to), page, size, total);
    }
}