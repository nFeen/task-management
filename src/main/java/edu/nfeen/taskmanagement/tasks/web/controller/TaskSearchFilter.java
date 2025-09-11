package edu.nfeen.taskmanagement.tasks.web.controller;

import edu.nfeen.taskmanagement.tasks.domain.TaskPriority;
import edu.nfeen.taskmanagement.tasks.domain.TaskStatus;

public record TaskSearchFilter(
        Long creatorId,
        Long assignedUserId,
        TaskStatus status,
        TaskPriority priority,
        Integer pageSize,
        Integer pageNum
) {}
