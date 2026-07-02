package com.example.Task_Management.Controller;
import com.example.Task_Management.Entity.Task;
import com.example.Task_Management.Entity.TaskChecklist;
import com.example.Task_Management.Repository.TaskChecklistRepository;
import com.example.Task_Management.Repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@Controller
@RequestMapping("/tasks")
public class TaskChecklistController {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskChecklistRepository checklistRepository;

    @GetMapping("/{taskId}/checklist")
    public String viewChecklist(@PathVariable Long taskId, Model model) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        List<TaskChecklist> checklistItems =
                checklistRepository.findByTask_TaskId(taskId);

        model.addAttribute("task", task);
        model.addAttribute("checklistItems", checklistItems);

        return "admin/checklist";
    }
    @PostMapping("/{taskId}/checklist/add")
    public String addChecklistItem(@PathVariable Long taskId,
                                   @RequestParam("itemName") String itemName,
                                   @RequestParam(value = "description", required = false) String description,
                                   Model model){

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        TaskChecklist checklist = new TaskChecklist();

        checklist.setItemName(itemName);
        checklist.setDescription(description);
        checklist.setCompleted(false);
        checklist.setTask(task);

        checklistRepository.save(checklist);

        List<TaskChecklist> checklistItems =
                checklistRepository.findByTask_TaskId(taskId);

        model.addAttribute("task", task);
        model.addAttribute("checklistItems", checklistItems);

        return "admin/checklist";
    }
    @GetMapping("/checklist/delete/{id}")
    public String deleteChecklistItem(@PathVariable Long id) {

        TaskChecklist checklist = checklistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Checklist item not found"));

        Long taskId = checklist.getTask().getTaskId();

        checklistRepository.delete(checklist);

        return "redirect:/tasks/" + taskId + "/checklist";
    }
}