package com.example.Task_Management.Controller;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import com.example.Task_Management.DTO.MessageDTO;
import java.util.Map;
import com.example.Task_Management.DTO.ProjectProgressDTO;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.example.Task_Management.Entity.AdminNotification;
import com.example.Task_Management.Entity.Employee;
import com.example.Task_Management.Entity.EmployeeMessage;
import com.example.Task_Management.Entity.EmployeeNotification;
import com.example.Task_Management.Entity.Task;
import com.example.Task_Management.Entity.TaskReport;
import com.example.Task_Management.Repository.AdminNotificationRepository;
import com.example.Task_Management.Repository.EmployeeMessageRepository;
import com.example.Task_Management.Repository.EmployeeNotificationRepository;
import com.example.Task_Management.Repository.EmployeeRepository;
import com.example.Task_Management.Repository.ProjectRepository;
import com.example.Task_Management.Repository.TaskReportRepository;
import com.example.Task_Management.Repository.TaskRepository;
import com.example.Task_Management.Service.AdminNotificationService;
import com.example.Task_Management.Service.EmployeeNotificationService;
import jakarta.servlet.http.HttpSession;
@Controller
public class HomeController {
        @Autowired
        private EmployeeRepository employeeRepository;
        @Autowired
        private ProjectRepository projectRepository;
        @Autowired
        private TaskReportRepository taskReportRepository;
        @Autowired
        private AdminNotificationRepository adminNotificationRepository;
        @Autowired
        private JavaMailSender mailSender;
        @Autowired
        private TaskRepository taskRepository;
        @Autowired
        private EmployeeNotificationRepository employeeNotificationRepository;
        @Autowired
        private EmployeeNotificationService employeeNotificationService;
        @Autowired
        private EmployeeMessageRepository employeeMessageRepository;

        @Autowired
        private AdminNotificationService adminNotificationService;
        @Autowired
        private SimpMessagingTemplate messagingTemplate;
        @GetMapping("/")
        public String loginPage() {
                return "Login";
        }

        @GetMapping("/Emp_Index")
        public String home(HttpSession session,
                        Model model) {

                Employee employee = (Employee) session.getAttribute("loggedEmployee");

                if (employee == null) {
                        return "redirect:/";
                }

                List<Task> myTasks = taskRepository.findByEmployee(employee);

                long totalTasks = myTasks.size();
                long completedCount = myTasks.stream()
                                .filter(task -> "Completed".equalsIgnoreCase(task.getStatus()))
                                .count();
                long pendingCount = myTasks.stream()
                                .filter(task -> "Pending".equalsIgnoreCase(task.getStatus()))
                                .count();
                long overdueCount = myTasks.stream()
                                .filter(task -> task.getDeadline() != null
                                                && task.getDeadline().isBefore(LocalDate.now())
                                                && !"Completed".equalsIgnoreCase(task.getStatus()))
                                .count();
                long upcomingDeadlines = myTasks.stream()
                                .filter(task -> task.getDeadline() != null
                                                && !task.getDeadline().isBefore(LocalDate.now())
                                                && task.getDeadline().isBefore(LocalDate.now().plusDays(7)))
                                .count();

                model.addAttribute("employee", employee);
                model.addAttribute("myTasks", myTasks);
                model.addAttribute("totalTasks", totalTasks);
                model.addAttribute("completedCount", completedCount);
                model.addAttribute("pendingCount", pendingCount);
                model.addAttribute("overdueCount", overdueCount);
                model.addAttribute("upcomingDeadlines", upcomingDeadlines);

                return "Emp_Index";
        }


        @GetMapping("/Admin_Index")
        public String admin(Model model) {

                long employeeCount = employeeRepository.count();

                long projectCount = projectRepository.count();

                LocalDate firstDay = LocalDate.now().withDayOfMonth(1);
                LocalDate lastDay = firstDay.plusMonths(1).minusDays(1);

                long employeesThisMonth = employeeRepository.countByJoiningDateBetween(
                                firstDay,
                                lastDay);

                List<Employee> employees = employeeRepository.findAll();
                List<Task> tasks = taskRepository.findAll();

                long overdueTasks = tasks.stream()
                                .filter(task -> task.getDeadline() != null
                                                && task.getDeadline().isBefore(LocalDate.now())
                                                && !"Completed".equalsIgnoreCase(task.getStatus()))
                                .count();

                model.addAttribute("employeeCount", employeeCount);
                model.addAttribute("employeesThisMonth", employeesThisMonth);

                model.addAttribute("projectCount", projectCount);
                model.addAttribute("taskCount", taskRepository.count());
                model.addAttribute("overdueTasks", overdueTasks);
                model.addAttribute("employees", employees);
                model.addAttribute("tasks", tasks);

                return "Admin_Index";
        }

        @GetMapping("/employeeNotifications")
        public String employeeNotifications(HttpSession session,
                        Model model) {

                Employee employee = (Employee) session.getAttribute("loggedEmployee");

                if (employee == null) {
                        return "redirect:/";
                }

                List<EmployeeNotification> notifications = employeeNotificationRepository
                                .findByEmployeeOrderByCreatedAtDesc(employee);

                model.addAttribute("notifications", notifications);

                return "employee/employeeNotifications";
        }

        @GetMapping("/adminNotifications")
        public String adminNotifications(Model model) {

                List<AdminNotification> notifications = adminNotificationRepository
                                .findAllByOrderByCreatedAtDesc();

                model.addAttribute("notifications",
                                notifications);

                return "admin/adminNotifications";
        }
        @GetMapping("/sentMessagesStatus")
        public String sentMessagesStatus(Model model) {

                List<EmployeeNotification> messages =
                        employeeNotificationRepository
                                .findByTypeOrderByCreatedAtDesc("ADMIN_MESSAGE");

                model.addAttribute("messages", messages);

                return "admin/sentMessagesStatus";
        }
        @PostMapping("/markAllAdminNotificationsRead")
        @ResponseBody
        public String markAllAdminNotificationsRead() {

                List<AdminNotification> unreadNotifications = adminNotificationRepository.findByIsReadFalse();

                for (AdminNotification notification : unreadNotifications) {

                        notification.setRead(true);

                }

                adminNotificationRepository.saveAll(unreadNotifications);

                return "success";
        }

        @GetMapping("/contactAdmin")
        public String contactAdmin() {

                return "employee/contactAdmin";
        }

        @GetMapping("/contactEmployees")
        public String contactEmployees(Model model) {

                model.addAttribute("employees",
                                employeeRepository.findAll());

                return "admin/contactEmployees";
        }

        @GetMapping("/myMessages")
        public String myMessages(HttpSession session,
                        Model model) {

                Employee employee = (Employee) session.getAttribute("loggedEmployee");

                if (employee == null) {
                        return "redirect:/";
                }

                List<EmployeeMessage> messages = employeeMessageRepository
                                .findByEmployeeOrderByCreatedAtDesc(employee);

                model.addAttribute("messages", messages);

                return "employee/myMessages";
        }

        @GetMapping("/employeeMessages")
        public String employeeMessages(Model model) {

                List<EmployeeMessage> messages = employeeMessageRepository.findAllWithEmployee();

                model.addAttribute("messages", messages);

                return "admin/employeeMessages";
        }
        @GetMapping("/viewEmployeeMessage/{id}")
        public String viewEmployeeMessage(@PathVariable Integer id,
                                          Model model) {

                EmployeeMessage message =
                        employeeMessageRepository.findById(id)
                                .orElse(null);

                if (message == null) {
                        return "redirect:/employeeMessages";
                }

                message.setRead(true);

                employeeMessageRepository.save(message);

                model.addAttribute("message", message);

                return "admin/viewEmployeeMessage";
        }

        @GetMapping("/viewTaskReport/{id}")
        public ResponseEntity<Resource> viewTaskReport(@PathVariable Integer id)
                        throws IOException {

                TaskReport report = taskReportRepository.findById(id)
                                .orElse(null);

                if (report == null) {
                        return ResponseEntity.notFound().build();
                }

                Path path = Paths.get(report.getFilePath());

                Resource resource = new UrlResource(path.toUri());

                if (!resource.exists() || !resource.isReadable()) {
                        return ResponseEntity.notFound().build();
                }

                String fileName = report.getFileName().toLowerCase();

                MediaType mediaType;
                String disposition;

                if (fileName.endsWith(".pdf")) {

                        mediaType = MediaType.APPLICATION_PDF;
                        disposition = "inline";

                } else if (fileName.endsWith(".jpg")
                                || fileName.endsWith(".jpeg")) {

                        mediaType = MediaType.IMAGE_JPEG;
                        disposition = "inline";

                } else if (fileName.endsWith(".png")) {

                        mediaType = MediaType.IMAGE_PNG;
                        disposition = "inline";

                } else {

                        // DOC, DOCX and other files
                        mediaType = MediaType.APPLICATION_OCTET_STREAM;
                        disposition = "attachment";
                }

                return ResponseEntity.ok()
                                .contentType(mediaType)
                                .header(HttpHeaders.CONTENT_DISPOSITION,
                                                disposition + "; filename=\"" + report.getFileName() + "\"")
                                .body(resource);
        }

        @GetMapping("/downloadTaskReport/{id}")
        public ResponseEntity<Resource> downloadTaskReport(
                        @PathVariable Integer id) throws IOException {

                TaskReport report = taskReportRepository.findById(id)
                                .orElse(null);

                if (report == null) {
                        return ResponseEntity.notFound().build();
                }

                Path path = Paths.get(report.getFilePath());

                Resource resource = new UrlResource(path.toUri());

                if (!resource.exists() || !resource.isReadable()) {
                        return ResponseEntity.notFound().build();
                }

                return ResponseEntity.ok()
                                .header(HttpHeaders.CONTENT_DISPOSITION,
                                                "attachment; filename=\"" + report.getFileName() + "\"")
                                .body(resource);
        }

        @GetMapping("/adminReports")
        public String adminReports(Model model) {

                List<TaskReport> reports = taskReportRepository.findAll();

                reports.sort((r1, r2) -> r2.getUploadedAt()
                                .compareTo(r1.getUploadedAt()));

                model.addAttribute("reports", reports);

                return "admin/reports";
        }

        @GetMapping("/employeeFiles")
        public String employeeFiles(HttpSession session,
                        Model model) {

                Employee employee = (Employee) session.getAttribute("loggedEmployee");

                if (employee == null) {
                        return "redirect:/";
                }

                List<Task> tasks = taskRepository.findByEmployee(employee);

                model.addAttribute("tasks", tasks);
                Map<Long, TaskReport> reportMap = new HashMap<>();

                for (Task task : tasks) {

                        taskReportRepository.findByTask(task)
                                        .ifPresent(report -> reportMap.put(task.getTaskId(), report));

                }

                model.addAttribute("reportMap", reportMap);
                return "employee/files";
        }

        @PostMapping("/uploadTaskReport")
        public String uploadTaskReport(@RequestParam("taskId") Long taskId,
                        @RequestParam("file") MultipartFile file,
                        HttpSession session) {

                Employee employee = (Employee) session.getAttribute("loggedEmployee");

                if (employee == null) {
                        return "redirect:/";
                }

                try {

                        Task task = taskRepository.findById(taskId).orElse(null);

                        if (task == null) {
                                return "redirect:/";
                        }

                        // Upload logic will come in next step
                        String fileName = System.currentTimeMillis()
                                        + "_"
                                        + file.getOriginalFilename();

                        String uploadDir = "D:/TaskoPadStoragereports/reports/";

                        File uploadPath = new File(uploadDir);

                        if (!uploadPath.exists()) {
                                uploadPath.mkdirs();
                        }

                        Path path = Paths.get(uploadDir + fileName);

                        Files.copy(file.getInputStream(),
                                        path,
                                        StandardCopyOption.REPLACE_EXISTING);

                        TaskReport report = taskReportRepository
                                        .findByTask(task)
                                        .orElse(new TaskReport());

                        report.setTask(task);
                        report.setEmployee(employee);
                        report.setFileName(fileName);
                        report.setFilePath(path.toString());
                        report.setUploadedAt(LocalDateTime.now());

                        taskReportRepository.save(report);
                        AdminNotification notification = new AdminNotification();

                        notification.setMessage(
                                        "📄 " + employee.getName()
                                                        + " submitted the report for task '"
                                                        + task.getTaskTitle() + "'.");

                        notification.setType("REPORT");

                        notification.setCreatedAt(LocalDateTime.now());

                        adminNotificationRepository.save(notification);

                } catch (Exception e) {
                        e.printStackTrace();
                }

                return "redirect:/employeeFiles";
        }

        @PostMapping("/sendMessageToEmployees")
        @ResponseBody
        public String sendMessageToEmployees(
                        @RequestParam String subject,
                        @RequestParam String message,
                        @RequestParam(required = false) List<Integer> employeeIds) {

                if (employeeIds == null || employeeIds.isEmpty()) {
                        return "noEmployee";
                }

                for (Integer employeeId : employeeIds) {

                        Employee employee = employeeRepository
                                        .findById(employeeId)
                                        .orElse(null);

                        if (employee != null) {

                                employeeNotificationService.createNotification(
                                                employee,
                                                "📨 " + subject + "\n" + message,
                                                "ADMIN_MESSAGE");
                        }
                }

                return "success";
        }

        @PostMapping("/sendMessageToAdmin")
        @ResponseBody
        public String sendMessageToAdmin(HttpSession session,
                        @RequestParam String subject,
                        @RequestParam String message) {

                Employee employee = (Employee) session.getAttribute("loggedEmployee");

                if (employee == null) {
                        return "error";
                }

                EmployeeMessage employeeMessage = new EmployeeMessage();

                employeeMessage.setEmployee(employee);
                employeeMessage.setSubject(subject);
                employeeMessage.setMessage(message);
                employeeMessage.setCreatedAt(LocalDateTime.now());
                employeeMessage.setRead(false);

                employeeMessageRepository.save(employeeMessage);

                adminNotificationService.createNotification(
                                employee.getName()
                                                + " sent a message: "
                                                + subject,
                                "EMPLOYEE_MESSAGE");

                return "success";
        }

        @PostMapping("/markAllNotificationsRead")
        @ResponseBody
        public String markAllNotificationsRead(HttpSession session) {

                Employee employee = (Employee) session.getAttribute("loggedEmployee");

                if (employee == null) {
                        return "error";
                }

                List<EmployeeNotification> unreadNotifications = employeeNotificationRepository
                                .findByEmployeeAndIsReadFalse(employee);

                for (EmployeeNotification notification : unreadNotifications) {

                        notification.setRead(true);

                }

                employeeNotificationRepository.saveAll(unreadNotifications);

                return "success";
        }

        @GetMapping("/addEmployee")
        public String addEmployeePage() {
                return "addEmployee";
        }

        @PostMapping("/saveEmployee")
        @ResponseBody
        public String saveEmployee(
                        Employee employee,
                        @RequestParam("profileImage") MultipartFile profileImage,
                        Model model) {

                try {

                        // Save Profile Image
                        if (!profileImage.isEmpty()) {

                                String fileName = System.currentTimeMillis() + "_" +
                                                profileImage.getOriginalFilename();

                                String uploadDir = System.getProperty("user.dir")
                                                + "/uploads/";

                                File dir = new File(uploadDir);

                                if (!dir.exists()) {
                                        dir.mkdirs();
                                }

                                profileImage.transferTo(
                                                new File(uploadDir + fileName));

                                employee.setImagePath(fileName);
                        }
                        boolean isNewEmployee = (employee.getId() == null);
                        // Generate Password
                        String generatedPassword = "";

                        if (isNewEmployee) {

                                generatedPassword = "EMP" + (int) (Math.random() * 10000);

                                BCryptPasswordEncoder encoder =
                                        new BCryptPasswordEncoder();

                                String encryptedPassword =
                                        encoder.encode(generatedPassword);

                                employee.setPassword(encryptedPassword);

                        } else {

                                Employee oldEmployee = employeeRepository
                                                .findById(employee.getId())
                                                .orElse(null);

                                if (oldEmployee != null) {

                                        employee.setPassword(
                                                        oldEmployee.getPassword());
                                        if (profileImage.isEmpty()) {

                                                employee.setImagePath(
                                                                oldEmployee.getImagePath());
                                        }
                                }
                        }

                        // Save Employee
                        employeeRepository.save(employee);

                        // Send Email
                        if (isNewEmployee) {

                                SimpleMailMessage message = new SimpleMailMessage();

                                message.setTo(employee.getEmail());

                                message.setSubject(
                                                "TaskoPad Login Credentials");

                                message.setText(
                                                "Welcome To TaskoPad\n\n"
                                                                + "Email : " + employee.getEmail()
                                                                + "\nPassword : " + generatedPassword);

                                mailSender.send(message);
                        }

                        // Success Data
                        model.addAttribute(
                                        "email",
                                        employee.getEmail());

                        model.addAttribute(
                                        "password",
                                        generatedPassword);
                        if (!isNewEmployee) {

                                return "updated";
                        }

                        return "success|" +
                                        employee.getEmail() +
                                        "|" +
                                        generatedPassword;

                } catch (Exception e) {

                        e.printStackTrace();

                        model.addAttribute(
                                        "error",
                                        "Employee Save Failed");

                        model.addAttribute("email", null);
                        model.addAttribute("password", null);

                        return "error";
                }
        }

        @PostMapping("/doLogin")
        public String doLogin(@RequestParam String role,
                        @RequestParam String email,
                        @RequestParam String password,
                        HttpSession session) {

                // Admin Login
                if (role.equals("Admin")
                                && email.equals("admin@gmail.com")
                                && password.equals("admin123")) {

                        session.removeAttribute("loginError");
                        return "redirect:/Admin_Index";
                }

                // Employee Login
                if (role.equals("Employee")) {

                        Employee employee =
                                employeeRepository.findByEmail(email);

                        if (employee != null) {

                                BCryptPasswordEncoder encoder =
                                        new BCryptPasswordEncoder();

                                if (encoder.matches(
                                        password,
                                        employee.getPassword())) {

                                        session.removeAttribute("loginError");

                                        session.setAttribute(
                                                "loggedEmployee",
                                                employee);

                                        return "redirect:/Emp_Index";
                                }
                        }
                }

                // Wrong Credentials
                session.setAttribute("loginError",
                                "Invalid Email or Password");

                return "redirect:/";
        }
        @GetMapping("/adminChat")
        public String adminChat(Model model) {

                model.addAttribute("employees", employeeRepository.findAll());

                return "admin/chat";
        }
        @GetMapping("/conversation/{employeeId}")
        public String conversation(@PathVariable Integer employeeId,
                                   Model model) {

                Employee employee = employeeRepository
                        .findById(employeeId)
                        .orElse(null);

                // Mark employee messages as read
                List<EmployeeMessage> unreadMessages =
                        employeeMessageRepository
                                .findByEmployeeAndSenderAndIsReadFalse(
                                        employee,
                                        "EMPLOYEE");

                for (EmployeeMessage msg : unreadMessages) {
                        msg.setRead(true);
                }

                employeeMessageRepository.saveAll(unreadMessages);
                for (EmployeeMessage msg : unreadMessages) {

                        MessageDTO dto = new MessageDTO();
                        dto.setMessageId(msg.getId());
                        dto.setEmployeeId(employee.getId());
                        dto.setSender(msg.getSender());
                        dto.setMessage(msg.getMessage());
                        dto.setRead(true);
                        dto.setTime(msg.getCreatedAt().toString());

                        messagingTemplate.convertAndSend(
                                "/topic/chat/" + employee.getId(),
                                dto
                        );
                }

                // Load all messages
                List<EmployeeMessage> messages =
                        employeeMessageRepository
                                .findByEmployeeOrderByCreatedAtAsc(employee);

                model.addAttribute("employee", employee);
                model.addAttribute("messages", messages);

                return "admin/conversation";
        }
        @GetMapping("/conversationMessages/{employeeId}")
        public String conversationMessages(@PathVariable Integer employeeId,
                                           Model model) {

                Employee employee = employeeRepository
                        .findById(employeeId)
                        .orElse(null);

                List<EmployeeMessage> messages =
                        employeeMessageRepository
                                .findByEmployeeOrderByCreatedAtAsc(employee);

                model.addAttribute("messages", messages);

                return "admin/chatMessages";
        }
        @GetMapping("/employeeChatMessages")
        public String employeeChatMessages(HttpSession session,
                                           Model model) {

                Employee employee =
                        (Employee) session.getAttribute("loggedEmployee");

                List<EmployeeMessage> messages =
                        employeeMessageRepository
                                .findByEmployeeOrderByCreatedAtAsc(employee);

                model.addAttribute("messages", messages);

                return "employee/chatMessages";
        }
        @PostMapping("/sendChatMessage")
        @ResponseBody
        public String sendChatMessage(

                @RequestParam List<Integer> employeeIds,
                @RequestParam String message) {

                for (Integer employeeId : employeeIds) {

                        Employee employee = employeeRepository
                                .findById(employeeId)
                                .orElse(null);

                        if (employee == null) {
                                continue;
                        }

                        EmployeeMessage chat = new EmployeeMessage();

                        chat.setEmployee(employee);
                        chat.setMessage(message);
                        chat.setSender("ADMIN");
                        chat.setCreatedAt(LocalDateTime.now());
                        chat.setRead(false);

                        employeeMessageRepository.save(chat);

                        MessageDTO dto = new MessageDTO();

                        dto.setMessageId(chat.getId());
                        dto.setEmployeeId(employee.getId());
                        dto.setSender(chat.getSender());
                        dto.setMessage(chat.getMessage());
                        dto.setRead(chat.isRead());
                        dto.setTime(chat.getCreatedAt().toString());

                        messagingTemplate.convertAndSend(
                                "/topic/chat/" + employee.getId(),
                                dto
                        );
                }

                return "success";
        }
        @GetMapping("/employeeChat")
        public String employeeChat(HttpSession session,
                                   Model model) {

                Employee employee =
                        (Employee) session.getAttribute("loggedEmployee");

                // Mark all unread admin messages as read
                List<EmployeeMessage> unreadMessages =
                        employeeMessageRepository
                                .findByEmployeeAndSenderAndIsReadFalse(
                                        employee,
                                        "ADMIN");

                for (EmployeeMessage msg : unreadMessages) {
                        msg.setRead(true);
                }

                employeeMessageRepository.saveAll(unreadMessages);
                for (EmployeeMessage msg : unreadMessages) {

                        MessageDTO dto = new MessageDTO();
                        dto.setMessageId(msg.getId());
                        dto.setEmployeeId(employee.getId());
                        dto.setMessage(msg.getMessage());
                        dto.setSender(msg.getSender());
                        dto.setRead(true);
                        dto.setTime(msg.getCreatedAt().toString());

                        messagingTemplate.convertAndSend(
                                "/topic/chat/" + employee.getId(),
                                dto
                        );
                }

                // Load all messages
                List<EmployeeMessage> messages =
                        employeeMessageRepository
                                .findByEmployeeOrderByCreatedAtAsc(employee);

                model.addAttribute("employee", employee);
                model.addAttribute("messages", messages);

                return "employee/chat";
        }
        @PostMapping("/sendEmployeeMessage")
        @ResponseBody
        public String sendEmployeeMessage(
                @RequestParam String message,
                HttpSession session) {

                Employee employee =
                        (Employee) session.getAttribute("loggedEmployee");

                if (employee == null) {
                        return "error";
                }

                EmployeeMessage chat = new EmployeeMessage();

                chat.setEmployee(employee);
                chat.setMessage(message);
                chat.setSender("EMPLOYEE");
                chat.setCreatedAt(LocalDateTime.now());
                chat.setRead(false);

                employeeMessageRepository.save(chat);

                MessageDTO dto = new MessageDTO();

                dto.setMessageId(chat.getId());
                dto.setEmployeeId(employee.getId());
                dto.setSender(chat.getSender());
                dto.setMessage(chat.getMessage());
                dto.setRead(chat.isRead());
                dto.setTime(chat.getCreatedAt().toString());

                messagingTemplate.convertAndSend(
                        "/topic/chat/" + employee.getId(),
                        dto
                );

                return "success";
        }

        @GetMapping("/logout")
        public String logout(HttpSession session) {

                session.invalidate();

                return "redirect:/";
        }
}