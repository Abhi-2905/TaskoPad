package com.example.Task_Management.Service;



import com.example.Task_Management.Entity.Employee;
import com.example.Task_Management.Repository.EmployeeRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    public List<Employee> getAllEmployees(){

        return employeeRepository.findAll();


    }
}
