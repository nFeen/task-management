package edu.nfeen.taskmanagement.controller;

import edu.nfeen.taskmanagement.Task;
import edu.nfeen.taskmanagement.service.TaskService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    private final Logger log = LoggerFactory.getLogger(TaskController.class);

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<List<Task>> findAllTasks() {
        log.info("Returning all tasks");
        List<Task> tasks = taskService.findAllTasks();
        log.info("Returned all tasks");
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> findTaskById(@PathVariable long id) {
        log.info("Returning task with id {}", id);
        try {
            Task task = taskService.findTaskById(id);
            log.info("Returned task with id {}", id);
            return ResponseEntity.ok(task);
        } catch (EntityNotFoundException | NoSuchElementException e) {
            log.error("Task with id {} not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody Task task) {
        log.info("Creating new task");
        try {
            Task createdTask = taskService.createTask(task);
            log.info("Task created");
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
        } catch (IllegalArgumentException e) {
            log.error("Failed to create task: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody Task task) {
        log.info("Updating task with id {}", id);
        try {
            Task updatedTask = taskService.updateTask(id, task);
            log.info("Updated task with id {}", id);
            return ResponseEntity.ok(updatedTask);
        } catch (EntityNotFoundException e) {
            log.error("Failed to update task: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            log.error("Failed to update task: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Void> completeTask(@PathVariable Long id) {
        log.info("Completing task with id {}", id);
        try {
            taskService.completeTask(id);
            log.info("Completed task with id {}", id);
            return ResponseEntity.ok().build();
        } catch (EntityNotFoundException e) {
            log.error("Error completing task: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<String> startTask(@PathVariable Long id) {
        log.info("Starting task with id {}", id);
        try {
            taskService.startTask(id);
            log.info("Started task with id {}", id);
            return ResponseEntity.ok().build();
        } catch (EntityNotFoundException e) {
            log.error("Error starting task: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.error("Error starting task: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        log.info("Deleting task with id {}", id);
        try {
            taskService.deleteTask(id);
            log.info("Deleted task with id {}", id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        } catch (EntityNotFoundException e) {
            log.error("Error deleting task: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
