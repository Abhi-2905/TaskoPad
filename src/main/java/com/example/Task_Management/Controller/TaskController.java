package com.example.Task_Management.Controller;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.example.Task_Management.Entity.Employee;
import com.example.Task_Management.Entity.Task;
import com.example.Task_Management.Entity.TaskChecklist;
import com.example.Task_Management.Entity.project;
import com.example.Task_Management.Repository.EmployeeRepository;
import com.example.Task_Management.Repository.ProjectRepository;
import com.example.Task_Management.Repository.TaskChecklistRepository;
import com.example.Task_Management.Repository.TaskRepository;
import com.example.Task_Management.Service.AdminNotificationService;
import com.example.Task_Management.Service.EmployeeNotificationService;

import jakarta.servlet.http.HttpSession;

@Controller
public class TaskController {

        @Autowired
        private ProjectRepository projectRepository;
        @Autowired
        private TaskRepository taskRepository;
        @Autowired
        private AdminNotificationService adminNotificationService;
        @Autowired
        private EmployeeRepository employeeRepository;
        @Autowired
        private TaskChecklistRepository checklistRepository;
        @Autowired
        private EmployeeNotificationService employeeNotificationService;

        @GetMapping("/task")
        public String taskPage(
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {

                Page<Task> taskPage = taskRepository.findAll(
                                PageRequest.of(page, 5));

                List<Task> allTasks = taskRepository.findAll();

                long totalTasks = allTasks.size();
                long pendingTasks = allTasks.stream()
                                .filter(task -> "Pending".equalsIgnoreCase(task.getStatus()))
                                .count();
                long completedTasks = allTasks.stream()
                                .filter(task -> "Completed".equalsIgnoreCase(task.getStatus()))
                                .count();
                long unassignedTasks = allTasks.stream()
                                .filter(task -> task.getEmployee() == null)
                                .count();

                model.addAttribute("task",
                                new Task());

                model.addAttribute(
                                "projects",
                                projectRepository.findAll());

                model.addAttribute(
                                "tasks",
                                taskPage.getContent());

                model.addAttribute(
                                "currentPage",
                                page);

                model.addAttribute(
                                "totalPages",
                                taskPage.getTotalPages());

                model.addAttribute("totalTasks", totalTasks);
                model.addAttribute("pendingTasks", pendingTasks);
                model.addAttribute("completedTasks", completedTasks);
                model.addAttribute("unassignedTasks", unassignedTasks);

                return "admin/task";
        }

        @PostMapping("/saveTask")
        @ResponseBody
        public String saveTask(
                        Task task,
                        @RequestParam(required = false) Integer projectId,
                        @RequestParam(required = false) MultipartFile attachment) {
                System.out.println("Attachment = " + attachment);
                if (projectId != null) {

                        project p = projectRepository
                                        .findById(projectId)
                                        .orElse(null);

                        task.setProject(p);
                }

                try {

                        if (attachment != null &&
                                        !attachment.isEmpty()) {
                                System.out.println("File Name = "
                                                + attachment.getOriginalFilename());
                                String uploadDir = System.getProperty("user.dir")
                                                + "/uploads/";

                                File dir = new File(uploadDir);

                                if (!dir.exists()) {
                                        dir.mkdirs();
                                }

                                String fileName = attachment.getOriginalFilename();

                                String filePath = uploadDir + fileName;

                                File destinationFile = new File(filePath);

                                attachment.transferTo(destinationFile);

                                task.setAttachmentName(fileName);
                                task.setAttachmentPath(filePath);
                        }

                } catch (Exception e) {

                        e.printStackTrace();
                }

                task.setStatus("Pending");

                taskRepository.save(task);

                return "success";
        }

        @GetMapping("/assignTask/{id}")
        public String assignTaskPage(
                        @PathVariable Long id,
                        Model model) {

                Task task = taskRepository
                                .findById(id)
                                .orElse(null);

                model.addAttribute("task", task);

                model.addAttribute(
                                "employees",
                                employeeRepository.findAll());

                return "admin/assignTask";
        }

        @PostMapping("/deleteTask/{id}")
        @ResponseBody
        public String deleteTask(
                        @PathVariable Long id) {

                taskRepository.deleteById(id);

                return "success";
        }

        @GetMapping("/getTask/{id}")
        @ResponseBody
        public Task getTask(
                        @PathVariable Long id) {

                return taskRepository
                                .findById(id)
                                .orElse(null);
        }

        @PostMapping("/saveAssignment")
        @ResponseBody
        public String saveAssignment(
                        @RequestParam Long taskId,
                        @RequestParam Integer employeeId) {
                System.out.println("SAVE ASSIGNMENT CALLED");
                Task task = taskRepository
                                .findById(taskId)
                                .orElse(null);

                Employee employee = employeeRepository
                                .findById(employeeId)
                                .orElse(null);

                if (task == null || employee == null) {
                        return "error";
                }

                Employee previousEmployee = task.getEmployee();

                task.setEmployee(employee);

                taskRepository.save(task);

                if (previousEmployee == null ||
                                !previousEmployee.getId().equals(employee.getId())) {

                        employeeNotificationService.createNotification(
                                        employee,
                                        "You have been assigned a new task: "
                                                        + task.getTaskTitle(),
                                        "TASK_ASSIGNED");
                }

                return "success";
        }

        @GetMapping("/employeeTasks")
        public String employeeTasks(
                        @RequestParam(defaultValue = "0") int page,
                        HttpSession session,
                        Model model) {

                Employee employee = (Employee) session.getAttribute("loggedEmployee");

                Page<Task> taskPage = taskRepository.findByEmployee(
                                employee,
                                PageRequest.of(page, 5));

                long pendingCount = taskRepository.countByEmployeeAndStatus(
                                employee,
                                "Pending");

                long completedCount = taskRepository.countByEmployeeAndStatus(
                                employee,
                                "Completed");

                long inProgressCount = taskRepository.countByEmployeeAndStatus(
                                employee,
                                "In Progress");

                model.addAttribute(
                                "totalTasks",
                                taskPage.getTotalElements());

                model.addAttribute(
                                "pendingCount",
                                pendingCount);

                model.addAttribute(
                                "completedCount",
                                completedCount);

                model.addAttribute(
                                "inProgressCount",
                                inProgressCount);

                model.addAttribute(
                                "myTasks",
                                taskPage.getContent());

                model.addAttribute(
                                "currentPage",
                                page);

                model.addAttribute(
                                "totalPages",
                                taskPage.getTotalPages());

                return "employee/myTasks";
        }

        @GetMapping("/searchMyTasks")
        public String searchMyTasks(
                        @RequestParam String keyword,
                        HttpSession session,
                        Model model) {

                Employee employee = (Employee) session.getAttribute("loggedEmployee");

                List<Task> myTasks;

                if (keyword == null || keyword.trim().isEmpty()) {

                        myTasks = taskRepository.findByEmployee(employee);

                } else {

                        myTasks = taskRepository
                                        .findByEmployeeAndTaskTitleContainingIgnoreCase(
                                                        employee,
                                                        keyword);
                }

                long pendingCount = myTasks.stream()
                                .filter(task -> "Pending".equals(task.getStatus()))
                                .count();

                long completedCount = myTasks.stream()
                                .filter(task -> "Completed".equals(task.getStatus()))
                                .count();

                long inProgressCount = myTasks.stream()
                                .filter(task -> "In Progress".equals(task.getStatus()))
                                .count();

                model.addAttribute("totalTasks", myTasks.size());
                model.addAttribute("pendingCount", pendingCount);
                model.addAttribute("completedCount", completedCount);
                model.addAttribute("inProgressCount", inProgressCount);
                model.addAttribute("currentPage", 0);
                model.addAttribute("totalPages", 1);
                model.addAttribute("myTasks", myTasks);

                return "employee/myTasks";
        }

        @GetMapping("/filterMyTasks")
        public String filterMyTasks(
                        @RequestParam String status,
                        HttpSession session,
                        Model model) {

                Employee employee = (Employee) session.getAttribute("loggedEmployee");

                List<Task> myTasks;

                if (status == null ||
                                status.equals("All")) {

                        myTasks = taskRepository.findByEmployee(employee);

                } else {

                        myTasks = taskRepository.findByEmployeeAndStatus(
                                        employee,
                                        status);
                }
                long pendingCount = myTasks.stream()
                                .filter(task -> "Pending".equals(task.getStatus()))
                                .count();

                long completedCount = myTasks.stream()
                                .filter(task -> "Completed".equals(task.getStatus()))
                                .count();

                long inProgressCount = myTasks.stream()
                                .filter(task -> "In Progress".equals(task.getStatus()))
                                .count();

                model.addAttribute("totalTasks", myTasks.size());
                model.addAttribute("pendingCount", pendingCount);
                model.addAttribute("completedCount", completedCount);
                model.addAttribute("inProgressCount", inProgressCount);
                model.addAttribute("currentPage", 0);
                model.addAttribute("totalPages", 1);
                model.addAttribute("myTasks", myTasks);

                return "employee/myTasks";
        }

        @GetMapping("/viewTaskFile/{id}")
        public ResponseEntity<Resource> viewTaskFile(
                        @PathVariable Long id) {

                Task task = taskRepository
                                .findById(id)
                                .orElse(null);

                if (task == null ||
                                task.getAttachmentPath() == null) {

                        return ResponseEntity.notFound().build();
                }

                Path path = Paths.get(task.getAttachmentPath());

                Resource resource;

                try {

                        resource = new UrlResource(path.toUri());

                } catch (Exception e) {

                        return ResponseEntity.notFound().build();
                }

                return ResponseEntity.ok()
                                .contentType(MediaType.APPLICATION_PDF)
                                .header(HttpHeaders.CONTENT_DISPOSITION,
                                                "inline; filename=\"" +
                                                                task.getAttachmentName() + "\"")
                                .body(resource);
        }

        @GetMapping("/downloadTaskFile/{id}")
        public ResponseEntity<Resource> downloadTaskFile(
                        @PathVariable Long id) {

                Task task = taskRepository
                                .findById(id)
                                .orElse(null);

                Path path = Paths.get(task.getAttachmentPath());

                Resource resource;

                try {

                        resource = new UrlResource(path.toUri());

                } catch (Exception e) {

                        return ResponseEntity.notFound().build();
                }

                return ResponseEntity.ok()
                                .header(HttpHeaders.CONTENT_DISPOSITION,
                                                "attachment; filename=\"" +
                                                                task.getAttachmentName() + "\"")
                                .body(resource);
        }

        @PostMapping("/updateProgress")
        @ResponseBody
        public String updateProgress(
                        @RequestParam Long taskId,
                        @RequestParam Integer progress) {

                Task task = taskRepository
                                .findById(taskId)
                                .orElse(null);

                if (task == null) {
                        return "error";
                }

                task.setProgress(progress);

                if (progress < 0 || progress > 100) {

                        return "invalid";
                }

                if (progress == 100) {

                        task.setStatus("Completed");

                } else if (progress > 0) {

                        task.setStatus("In Progress");

                } else {

                        task.setStatus("Pending");
                }

                taskRepository.save(task);

                return "success";
        }

        @GetMapping("/employeeChecklist/{taskId}")
        public String employeeChecklist(@PathVariable Long taskId,
                        Model model) {

                Task task = taskRepository.findById(taskId)
                                .orElse(null);

                List<TaskChecklist> checklistItems = checklistRepository.findByTask_TaskId(taskId);

                model.addAttribute("task", task);
                model.addAttribute("checklistItems", checklistItems);

                return "employee/employeeChecklist";
        }

        @PostMapping("/completeChecklist")
        @ResponseBody
        public String completeChecklist(@RequestParam Long checklistId) {

                TaskChecklist item = checklistRepository
                                .findById(checklistId)
                                .orElse(null);

                if (item == null) {
                        return "error";
                }

                item.setCompleted(true);

                checklistRepository.save(item);

                Task task = item.getTask();

                List<TaskChecklist> checklistItems = checklistRepository.findByTask_TaskId(task.getTaskId());

                long totalItems = checklistItems.size();

                long completedItems = 0;

                for (TaskChecklist checklist : checklistItems) {

                        if (checklist.getCompleted()) {
                                completedItems++;
                        }

                }

                int progress = 0;

                if (totalItems > 0) {

                        progress = (int) ((completedItems * 100) / totalItems);

                }

                task.setProgress(progress);

                if (progress == 100 &&
                                !"Completed".equalsIgnoreCase(task.getStatus())) {

                        task.setStatus("Completed");
                        adminNotificationService.createNotification(
                                        task.getEmployee().getName()
                                                        + " completed task: "
                                                        + task.getTaskTitle(),
                                        "TASK_COMPLETED");

                } else if (progress >0) {
                        task.setStatus("In Progress");
                } else {

                        task.setStatus("Pending");
                }
          taskRepository.save(task);

           return  "success";
        }

}