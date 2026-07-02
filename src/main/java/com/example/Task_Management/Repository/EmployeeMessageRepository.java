package com.example.Task_Management.Repository;
import org.springframework.data.jpa.repository.Query;
import com.example.Task_Management.Entity.EmployeeMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Task_Management.Entity.Employee;
import java.util.List;

public interface EmployeeMessageRepository
        extends JpaRepository<EmployeeMessage, Integer> {

    List<EmployeeMessage> findAllByOrderByCreatedAtDesc();
    List<EmployeeMessage> findByEmployeeOrderByCreatedAtDesc(Employee employee);
    List<EmployeeMessage> findByEmployeeOrderByCreatedAtAsc(Employee employee);
    List<EmployeeMessage> findByEmployeeAndSenderAndIsReadFalse(
            Employee employee,
            String sender);
    @Query("""
       SELECT em
       FROM EmployeeMessage em
       LEFT JOIN FETCH em.employee
       ORDER BY em.createdAt DESC
       """)
    List<EmployeeMessage> findAllWithEmployee();
    long countByIsReadFalse();

    List<EmployeeMessage> findByIsReadFalseOrderByCreatedAtDesc();

}