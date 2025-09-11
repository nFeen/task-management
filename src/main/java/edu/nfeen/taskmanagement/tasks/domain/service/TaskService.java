package edu.nfeen.taskmanagement.tasks.domain.service;

import edu.nfeen.taskmanagement.tasks.datasource.mapper.DatasourceMapper;
import edu.nfeen.taskmanagement.tasks.datasource.model.TaskEntity;
import edu.nfeen.taskmanagement.tasks.datasource.repository.TaskRepository;
import edu.nfeen.taskmanagement.tasks.domain.TaskStatus;
import edu.nfeen.taskmanagement.tasks.domain.model.Task;
import edu.nfeen.taskmanagement.tasks.web.controller.TaskSearchFilter;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
                taskRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Task with id " + id + " not found"))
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
        if (task.status() != null) {
            throw new IllegalArgumentException("Task status must be empty when creating a new task");
        }
        var taskEntity = datasourceMapper.toEntity(task);
        taskEntity.setId(null);
        taskEntity.setStatus(TaskStatus.CREATED);
        taskEntity.setDoneDateTime(null);
        return datasourceMapper.toDomain(taskRepository.save(taskEntity));
    }

    public Task updateTask(Long id, Task updatedTask) {
        TaskEntity taskEntity = taskRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        if (updatedTask.deadlineDate().isBefore(updatedTask.createDateTime())) {
            throw new IllegalArgumentException("Deadline date cannot be before create date");
        }
        if (taskEntity.getStatus() == TaskStatus.DONE && updatedTask.status() != TaskStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("You can't update completed task");
        }
        var newTask = datasourceMapper.toEntity(updatedTask);
        newTask.setId(taskEntity.getId());
        newTask.setDoneDateTime(null);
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
        TaskEntity taskEntity = taskRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Task with id " + id + " does not exist"));
        if (taskEntity.getStatus() == TaskStatus.DONE) {
            throw new IllegalStateException("Task with id " + id + " is already completed");
        }
        taskEntity.setStatus(TaskStatus.DONE);
        taskEntity.setDoneDateTime(LocalDateTime.now());
        taskRepository.save(taskEntity);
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
        taskEntity.setStatus(TaskStatus.IN_PROGRESS);
        taskRepository.save(taskEntity);
    }

    public List<Task> searchTasksByFilter(TaskSearchFilter filter) {
        int pageSize = filter.pageSize() != null ? filter.pageSize() : 10;
        int pageNum = filter.pageNum() != null ? filter.pageNum() : 0;

        var pageable = Pageable.ofSize(pageSize).withPage(pageNum);

        List<TaskEntity> entities = taskRepository.searchTasksByFilter(
                filter.creatorId(),
                filter.assignedUserId(),
                filter.status(),
                filter.priority(),
                pageable
        );

        return entities.stream()
                .map(datasourceMapper::toDomain)
                .toList();
    }
}
