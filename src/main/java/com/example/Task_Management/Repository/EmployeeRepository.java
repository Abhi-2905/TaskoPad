package com.example.Task_Management.Repository;
import java.time.LocalDate;
import com.example.Task_Management.Entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
public interface EmployeeRepository
        extends JpaRepository<Employee, Integer> {

    long countByJoiningDateBetween(
            LocalDate startDate,
            LocalDate endDate);

    Employee findByEmailAndPassword(
            String email,
            String password);

    Employee findByEmail(
            String email);

    Page<Employee>
    findByNameContainingIgnoreCaseAndDepartmentContainingIgnoreCase(
            String name,
            String department,
            Pageable pageable
    );
}