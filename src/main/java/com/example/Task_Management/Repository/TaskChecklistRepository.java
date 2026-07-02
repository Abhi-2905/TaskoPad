package com.example.Task_Management.Repository;
import com.example.Task_Management.Entity.TaskChecklist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskChecklistRepository extends JpaRepository<TaskChecklist, Long> {

    List<TaskChecklist> findByTask_TaskId(Long taskId);


}