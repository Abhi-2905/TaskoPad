package com.example.Task_Management.Controller;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.example.Task_Management.Entity.Employee;
import com.example.Task_Management.Entity.Task;
import com.example.Task_Management.Repository.TaskRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CalendarController {
    @Autowired
    private TaskRepository taskRepository;
    @GetMapping("/calendar")
    public String calendarPage() {
        return "employee/calendar";
    }

    @GetMapping("/calendar/events")
    @ResponseBody
    public List<Map<String, Object>> getCalendarEvents(HttpSession session) {

        Employee employee =
                (Employee) session.getAttribute("loggedEmployee");
        List<Task> tasks =
                taskRepository.findByEmployee(employee);
        List<Map<String, Object>> events = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getDeadline() != null) {
                Map<String, Object> event = new HashMap<>();
                event.put("title", task.getTaskTitle());
                event.put("start", task.getDeadline().toString());
                event.put("status", task.getStatus());
                event.put("priority", task.getPriority());
                event.put("deadline", task.getDeadline().toString());
                LocalDate today = LocalDate.now();
                if (task.getDeadline().isBefore(today)
                        && !"Completed".equalsIgnoreCase(task.getStatus())) {
                    event.put("color", "red");

                } else if ("Completed".equalsIgnoreCase(task.getStatus())) {

                    event.put("color", "green");

                } else if ("In Progress".equalsIgnoreCase(task.getStatus())) {
                    event.put("color", "#0d6efd");
                } else {

                    event.put("color", "orange");
                }
                events.add(event);
            }
        }
        return events;
    }
}