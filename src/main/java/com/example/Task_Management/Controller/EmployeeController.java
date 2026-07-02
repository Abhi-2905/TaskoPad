package com.example.Task_Management.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.RequestParam;
import com.example.Task_Management.Entity.Employee;
import com.example.Task_Management.Service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.Task_Management.Repository.EmployeeRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private EmployeeRepository employeeRepository;
    @GetMapping("/employees")
    public String employeePage(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Employee> employeePage =
                employeeRepository.findAll(
                        PageRequest.of(page, 5));

        model.addAttribute("employees",
                employeePage.getContent());

        model.addAttribute("currentPage",
                page);

        model.addAttribute("totalPages",
                employeePage.getTotalPages());

        return "admin/employees";
    }
    @PostMapping("/deleteEmployee/{id}")
    @ResponseBody
    public String deleteEmployee(@PathVariable Integer id) {

        employeeRepository.deleteById(id);

        return "success";
    }

    @GetMapping("/editEmployee/{id}")
    public String editEmployee(
            @PathVariable Integer id,
            Model model) {
        Employee employee =
                employeeRepository.findById(id)
                        .orElse(null);
        model.addAttribute("employee",
                employee);
        return "addEmployee";
    }

    @GetMapping("/employee/login")
    public String employeeLoginPage() {
        return "login";
    }

    @GetMapping("/searchEmployee")
    public String employeesPage(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String department,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Employee> employeePage =
                employeeRepository.findByNameContainingIgnoreCaseAndDepartmentContainingIgnoreCase(
                        keyword,
                        department,
                        PageRequest.of(page, 5)
                );

        model.addAttribute("employees",
                employeePage.getContent());

        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages",
                employeePage.getTotalPages());
        return "admin/employees";
    }
}

