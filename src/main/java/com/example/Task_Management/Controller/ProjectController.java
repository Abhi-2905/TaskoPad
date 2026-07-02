package com.example.Task_Management.Controller;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import jakarta.servlet.http.HttpSession;
import com.example.Task_Management.Entity.Task;
import com.example.Task_Management.Entity.project;
import com.example.Task_Management.Repository.ProjectRepository;
import com.example.Task_Management.Repository.TaskRepository;
import com.example.Task_Management.Entity.Employee;
@Controller
public class ProjectController {

        @Autowired
        private ProjectRepository projectRepository;
        @Autowired
        private TaskRepository taskRepository;

        @GetMapping("/addProject")
        public String addProjectPage() {
                return "addProject";
        }

        @PostMapping("/saveProject")
        @ResponseBody
        public String saveProject(project project) {

                System.out.println("===== SAVE PROJECT CALLED =====");
                System.out.println("PROJECT ID = " + project.getId());
                System.out.println("PROJECT NAME = " + project.getProjectName());

                projectRepository.save(project);

                return "success";
        }

        @GetMapping("/projects")
        public String projectsPage(
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {

                Page<project> projectPage = projectRepository.findAll(
                                PageRequest.of(page, 5));

                List<project> allProjects = projectRepository.findAll();

                long totalProjects = allProjects.size();
                long completedProjects = allProjects.stream()
                                .filter(p -> "Completed".equalsIgnoreCase(p.getStatus()))
                                .count();
                long inProgressProjects = allProjects.stream()
                                .filter(p -> "In Progress".equalsIgnoreCase(p.getStatus()))
                                .count();

                model.addAttribute(
                                "projects",
                                projectPage.getContent());

                model.addAttribute("totalProjects", totalProjects);
                model.addAttribute("completedProjects", completedProjects);
                model.addAttribute("inProgressProjects", inProgressProjects);

                model.addAttribute(
                                "currentPage",
                                page);

                model.addAttribute(
                                "totalPages",
                                projectPage.getTotalPages());

                return "admin/projects";
        }
        @GetMapping("/employeeProjectDetails/{id}")
        public String employeeProjectDetails(@PathVariable Integer id,
                                             HttpSession session,
                                             Model model) {

                Employee employee =
                        (Employee) session.getAttribute("loggedEmployee");

                if (employee == null) {
                        return "redirect:/";
                }

                project project = projectRepository
                        .findById(id)
                        .orElse(null);

                if (project == null) {
                        return "redirect:/employeeProjects";
                }

                // All tasks of this project
                List<Task> projectTasks =
                        taskRepository.findByProject(project);

                // Logged-in employee's tasks
                List<Task> myTasks =
                        projectTasks.stream()
                                .filter(task ->
                                        task.getEmployee() != null &&
                                                task.getEmployee().getId().equals(employee.getId()))
                                .toList();

                // Team Members
                List<Employee> teamMembers =
                        projectTasks.stream()
                                .map(Task::getEmployee)
                                .filter(Objects::nonNull)
                                .distinct()
                                .toList();

                // Statistics
                long totalTasks = projectTasks.size();

                long completedTasks =
                        projectTasks.stream()
                                .filter(t -> "Completed".equalsIgnoreCase(t.getStatus()))
                                .count();

                long pendingTasks =
                        projectTasks.stream()
                                .filter(t -> "Pending".equalsIgnoreCase(t.getStatus()))
                                .count();

                long inProgressTasks =
                        projectTasks.stream()
                                .filter(t -> "In Progress".equalsIgnoreCase(t.getStatus()))
                                .count();

                // Dynamic Project Status

                String projectStatus;

                if (totalTasks == 0) {

                        projectStatus = "Not Started";

                }
                else if (completedTasks == totalTasks) {

                        projectStatus = "Completed";

                }
                else if (inProgressTasks > 0 || completedTasks > 0) {

                        projectStatus = "In Progress";

                }
                else {

                        projectStatus = "Not Started";

                }

                model.addAttribute("projectStatus", projectStatus);

                int progress = 0;

                if (totalTasks > 0) {
                        progress = (int) ((completedTasks * 100) / totalTasks);
                }

                model.addAttribute("project", project);
                model.addAttribute("projectTasks", projectTasks);
                model.addAttribute("myTasks", myTasks);
                model.addAttribute("teamMembers", teamMembers);
                model.addAttribute("totalTasks", totalTasks);
                model.addAttribute("completedTasks", completedTasks);
                model.addAttribute("pendingTasks", pendingTasks);
                model.addAttribute("inProgressTasks", inProgressTasks);
                model.addAttribute("progress", progress);

                return "employee/projectDetails";
        }

        @GetMapping("/editProject/{id}")
        public String editProject(
                        @PathVariable Integer id,
                        Model model) {

                project project = projectRepository.findById(id)
                                .orElse(null);

                model.addAttribute("project", project);

                return "addProject";
        }


        @GetMapping("/deleteProject/{id}")
        public String deleteProject(
                        @PathVariable Integer id) {

                project p = projectRepository.findById(id)
                                .orElse(null);

                List<Task> tasks = taskRepository.findByProject(p);

                if (!tasks.isEmpty()) {

                        return "redirect:/Admin_Index?error=project_has_tasks";
                }

                String projectName = p.getProjectName();

                projectRepository.deleteById(id);

                return "redirect:/Admin_Index?success="
                                + projectName;
        }
        @GetMapping("/employeeProjects")
        public String employeeProjects(HttpSession session,
                                       Model model) {

                Employee employee =
                        (Employee) session.getAttribute("loggedEmployee");

                if (employee == null) {
                        return "redirect:/";
                }

                List<project> projects =
                        taskRepository.findProjectsByEmployee(employee);

// Calculate dynamic status for each project
                for (project p : projects) {

                        List<Task> tasks = taskRepository.findByProject(p);

                        long total = tasks.size();

                        long completed = tasks.stream()
                                .filter(t -> "Completed".equalsIgnoreCase(t.getStatus()))
                                .count();

                        long inProgress = tasks.stream()
                                .filter(t -> "In Progress".equalsIgnoreCase(t.getStatus()))
                                .count();

                        if (total == 0) {

                                p.setStatus("Not Started");

                        } else if (completed == total) {

                                p.setStatus("Completed");

                        } else if (inProgress > 0 || completed > 0) {

                                p.setStatus("In Progress");

                        } else {

                                p.setStatus("Not Started");

                        }

                }

                model.addAttribute("projects", projects);

                return "employee/projects";
        }


}