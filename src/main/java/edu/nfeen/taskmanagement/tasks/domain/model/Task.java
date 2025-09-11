package edu.nfeen.taskmanagement.tasks.domain.model;

import edu.nfeen.taskmanagement.tasks.domain.TaskPriority;
import edu.nfeen.taskmanagement.tasks.domain.TaskStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

import java.time.LocalDateTime;

public record Task(
        @Null
        Long id,
        @NotNull
        Long creatorId,
        @NotNull
        Long assignedUserId,
        TaskStatus status,
        @FutureOrPresent
        @NotNull
        LocalDateTime createDateTime,
        @Future
        @NotNull
        LocalDateTime deadlineDate,
        @NotNull
        TaskPriority taskPriority,
        @Null
        LocalDateTime doneDateTime
) {
}
