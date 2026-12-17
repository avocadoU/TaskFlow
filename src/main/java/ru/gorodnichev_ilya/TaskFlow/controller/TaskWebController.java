package ru.gorodnichev_ilya.TaskFlow.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.gorodnichev_ilya.TaskFlow.entity.Task;
import ru.gorodnichev_ilya.TaskFlow.repository.TaskRepository;
import ru.gorodnichev_ilya.TaskFlow.repository.UserRepository;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/view")
public class TaskWebController {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskWebController(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/tasks")
    public String taskListView(@RequestParam(required = false) String status,
                               Model model, Principal principal) {
        String filter = (status == null) ? "" : status.trim();
        String currentUsername = principal.getName();
        boolean isAdmin = currentUsername.equals("admin");

        List<Task> tasks = new ArrayList<>();
        for (Task t : taskRepository.findAll()) {
            String taskStatus = (t.getStatus() == null) ? "" : t.getStatus().trim();

            boolean mine = isAdmin
                    || (t.getAssignee() != null && t.getAssignee().getUsername().equals(currentUsername));

            if (mine && (filter.isEmpty() || taskStatus.equalsIgnoreCase(filter))) {
                tasks.add(t);
            }
        }

        model.addAttribute("tasks", tasks);
        model.addAttribute("newTask", new Task());
        model.addAttribute("selectedStatus", filter);
        return "tasks";
    }

    @PostMapping("/tasks/create")
    public String createTask(@ModelAttribute Task task, Principal principal) {
        task.setStatus("NEW");
        if (task.getPriority() == null) {
            task.setPriority(2);
        }
        task.setCreatedAt(LocalDateTime.now());
        userRepository.findByUsername(principal.getName()).ifPresent(task::setAssignee);
        taskRepository.save(task);
        return "redirect:/view/tasks";
    }

    @PostMapping("/tasks/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam String status) {
        Task task = taskRepository.findById(id).orElseThrow();
        task.setStatus(status);
        taskRepository.save(task);
        return "redirect:/view/tasks";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id) {
        taskRepository.deleteById(id);
        return "redirect:/view/tasks";
    }
}