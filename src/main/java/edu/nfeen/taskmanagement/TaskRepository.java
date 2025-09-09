package edu.nfeen.taskmanagement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    @Modifying
    @Query("""
            update TaskEntity t
            set t.status = :status
            where t.id = :id
            """)
    int setStatus(
            @Param("id") Long id,
            @Param("status") TaskStatus taskStatus
    );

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
}
