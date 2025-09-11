package edu.nfeen.taskmanagement.tasks.datasource.repository;

import edu.nfeen.taskmanagement.tasks.datasource.model.TaskEntity;
import edu.nfeen.taskmanagement.tasks.domain.TaskPriority;
import edu.nfeen.taskmanagement.tasks.domain.TaskStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    @Query("""
            select count(*)
            from TaskEntity t
            where t.assignedUserId = :userId
            and t.status = :status
            """)
    int countTasksByAssignedUserAndStatus(
            @Param("userId") Long id,
            @Param("status") TaskStatus status
    );

    @Query("""
            select t
            from TaskEntity t
            where (:creatorId is null or t.creatorId = :creatorId)
            and (:userId is null or t.assignedUserId = :userId)
            and (:status is null or t.status = :status)
            and (:priority is null or t.taskPriority = :priority)
            """)
    List<TaskEntity> searchTasksByFilter(
            @Param("creatorId") Long creatorId,
            @Param("userId") Long assignedUserId,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            Pageable pageable
    );
}
