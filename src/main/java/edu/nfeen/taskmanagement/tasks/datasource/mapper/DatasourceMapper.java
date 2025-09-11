package edu.nfeen.taskmanagement.tasks.datasource.mapper;

import edu.nfeen.taskmanagement.tasks.datasource.model.TaskEntity;
import edu.nfeen.taskmanagement.tasks.domain.model.Task;
import org.springframework.stereotype.Component;

@Component
public class DatasourceMapper {
    public Task toDomain(TaskEntity taskEntity) {
        return new Task(
                taskEntity.getId(),
                taskEntity.getCreatorId(),
                taskEntity.getAssignedUserId(),
                taskEntity.getStatus(),
                taskEntity.getCreateDateTime(),
                taskEntity.getDeadlineDate(),
                taskEntity.getPriority(),
                taskEntity.getDoneDateTime()
        );
    }

    public TaskEntity toEntity(Task task) {
        return new TaskEntity(
                task.id(),
                task.creatorId(),
                task.assignedUserId(),
                task.status(),
                task.createDateTime(),
                task.deadlineDate(),
                task.taskPriority(),
                task.doneDateTime()
        );
    }
}
