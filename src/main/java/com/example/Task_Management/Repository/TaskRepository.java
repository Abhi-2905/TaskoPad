package com.example.Task_Management.Repository;
import java.util.List;
import com.example.Task_Management.Entity.Task;
import com.example.Task_Management.Entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.Task_Management.Entity.project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
@Repository
public interface TaskRepository
        extends JpaRepository<Task, Long> {

    List<Task> findByEmployee(Employee employee);

    List<Task> findByProject(project project);
    List<Task> findByEmployeeAndTaskTitleContainingIgnoreCase(
            Employee employee,
            String keyword);
    List<Task> findByEmployeeAndStatus(
            Employee employee,
            String status);
    long countByEmployeeAndStatus(
            Employee employee,

            String status);
    Page<Task> findByEmployee(
            Employee employee,
            Pageable pageable);

    @Query("""
SELECT DISTINCT t.project
FROM Task t
WHERE t.employee = :employee
AND t.project IS NOT NULL
ORDER BY t.project.projectName
""")
    List<project> findProjectsByEmployee(@Param("employee") Employee employee);
    long countByProject(project project);

    long countByProjectAndStatus(project project, String status);
}