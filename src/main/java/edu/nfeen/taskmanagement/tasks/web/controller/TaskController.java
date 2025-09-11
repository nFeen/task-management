package edu.nfeen.taskmanagement.tasks.web.controller;

import edu.nfeen.taskmanagement.tasks.domain.TaskPriority;
import edu.nfeen.taskmanagement.tasks.domain.TaskStatus;
import edu.nfeen.taskmanagement.tasks.domain.model.Task;
import edu.nfeen.taskmanagement.tasks.domain.service.TaskService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    private final Logger log = LoggerFactory.getLogger(TaskController.class);

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> findTaskById(@PathVariable long id) {
        log.info("Returning task with id {}", id);
        Task task = taskService.findTaskById(id);
        log.info("Returned task with id {}", id);
        return ResponseEntity.ok(task);
    }

    @GetMapping
    public ResponseEntity<List<Task>> searchTasksByFilter(
            @RequestParam(name = "creatorId", required = false) Long creatorId,
            @RequestParam(name = "assignedUserId", required = false) Long assignedUserId,
            @RequestParam(name = "status", required = false) TaskStatus status,
            @RequestParam(name = "priority", required = false) TaskPriority priority,
            @RequestParam(name = "pageSize", required = false) Integer pageSize,
            @RequestParam(name = "pageNum", required = false) Integer pageNum
    ) {
        log.info("Searching for tasks by filter");
        var filter = new TaskSearchFilter(
                creatorId,
                assignedUserId,
                status,
                priority,
                pageSize,
                pageNum
        );
        List<Task> tasks = taskService.searchTasksByFilter(filter);
        return ResponseEntity.ok(tasks);
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody @Valid Task task) {
        log.info("Creating new task");
        Task createdTask = taskService.createTask(task);
        log.info("Task created");
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody @Valid Task task) {
        log.info("Updating task with id {}", id);
        Task updatedTask = taskService.updateTask(id, task);
        log.info("Updated task with id {}", id);
        return ResponseEntity.ok(updatedTask);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Void> completeTask(@PathVariable Long id) {
        log.info("Completing task with id {}", id);
        taskService.completeTask(id);
        log.info("Completed task with id {}", id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<String> startTask(@PathVariable Long id) {
        log.info("Starting task with id {}", id);
        taskService.startTask(id);
        log.info("Started task with id {}", id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        log.info("Deleting task with id {}", id);
        taskService.deleteTask(id);
        log.info("Deleted task with id {}", id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
