package edu.nfeen.taskmanagement.service;

import edu.nfeen.taskmanagement.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final DatasourceMapper datasourceMapper;

    public TaskService(TaskRepository taskRepository, DatasourceMapper datasourceMapper) {
        this.taskRepository = taskRepository;
        this.datasourceMapper = datasourceMapper;
    }

    public Task findTaskById(long id) {
        return datasourceMapper.toDomain(
                taskRepository.findById(id).orElseThrow(EntityNotFoundException::new)
        );
    }

    public List<Task> findAllTasks() {
        return taskRepository
                .findAll()
                .stream()
                .map(datasourceMapper::toDomain)
                .toList();
    }

    public Task createTask(Task task) {
        if (task.deadlineDate().isBefore(task.createDateTime())) {
            throw new IllegalArgumentException("Deadline date cannot be before create date");
        }
        if (task.id() != null) {
            throw new IllegalArgumentException("Task ID must be empty when creating a new task");
        }
        if (task.status() != null) {
            throw new IllegalArgumentException("Task status must be empty when creating a new task");
        }
        var taskEntity = new TaskEntity(
                null,
                task.creatorId(),
                task.assignedUserId(),
                TaskStatus.CREATED,
                task.createDateTime(),
                task.deadlineDate(),
                task.priority()
        );
        return datasourceMapper.toDomain(taskRepository.save(taskEntity));
    }

    public Task updateTask(Long id, Task updatedTask) {
        TaskEntity taskEntity = taskRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        if (updatedTask.deadlineDate().isBefore(updatedTask.createDateTime())) {
            throw new IllegalArgumentException("Deadline date cannot be before create date");
        }
        if (updatedTask.id() != null) {
            throw new IllegalArgumentException("Task ID must be empty when updating a new task");
        }
        if (taskEntity.getStatus() == TaskStatus.DONE) {
            throw new IllegalArgumentException("You can't update completed task");
        }
        var newTask = new TaskEntity(
                taskEntity.getId(),
                updatedTask.creatorId(),
                updatedTask.assignedUserId(),
                updatedTask.status(),
                updatedTask.createDateTime(),
                updatedTask.deadlineDate(),
                updatedTask.priority()
        );
        return datasourceMapper.toDomain(taskRepository.save(newTask));
    }

    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new EntityNotFoundException("Task with id " + id + " does not exist");
        }
        taskRepository.deleteById(id);
    }

    @Transactional
    public void completeTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new EntityNotFoundException("Task with id " + id + " does not exist");
        }
        taskRepository.setStatus(id, TaskStatus.DONE);
    }

    @Transactional
    public void startTask(Long id) {
        TaskEntity taskEntity = taskRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        if (taskEntity.getStatus() == TaskStatus.DONE) {
            throw new IllegalStateException("Task with id " + id + " is already completed");
        }
        if (taskEntity.getAssignedUserId() == null) {
            throw new IllegalArgumentException("Assigned user ID cannot be empty when starting a new task");
        }
        if (taskRepository.countTasksByAssignedUserAndStatus(taskEntity.getAssignedUserId(), TaskStatus.IN_PROGRESS) > 4) {
            throw new IllegalStateException("Assigned user can't have more than 4 tasks IN_PROGRESS");
        }
        taskRepository.setStatus(id, TaskStatus.IN_PROGRESS);
    }
}
