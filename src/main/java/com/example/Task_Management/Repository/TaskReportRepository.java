package com.example.Task_Management.Repository;


import com.example.Task_Management.Entity.Employee;
import com.example.Task_Management.Entity.Task;
import com.example.Task_Management.Entity.TaskReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskReportRepository
        extends JpaRepository<TaskReport, Integer> {

    List<TaskReport> findByEmployee(Employee employee);

    Optional<TaskReport> findByTask(Task task);

}