package com.example.server.web;

import com.example.server.model.GroupEntity;
import com.example.server.model.Task;
import com.example.server.repository.GroupRepository;
import com.example.server.repository.TaskRepository;
import com.example.server.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskRepository taskRepository;
    private final GroupRepository groupRepository;
    private final NotificationService notificationService;

    public TaskController(TaskRepository taskRepository, GroupRepository groupRepository, NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.groupRepository = groupRepository;
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<Task> all(@RequestParam(value = "groupId", required = false) Long groupId) {
        if (groupId == null) {
            return taskRepository.findAll();
        }
        Optional<GroupEntity> group = groupRepository.findById(groupId);
        return group.map(taskRepository::findByGroupEntity).orElse(List.of());
    }

    @PostMapping
    public ResponseEntity<Task> create(@RequestBody Task task) {
        if (task.getGroupEntity() != null && task.getGroupEntity().getId() != null) {
            groupRepository.findById(task.getGroupEntity().getId()).ifPresent(task::setGroupEntity);
        }
        Task saved = taskRepository.save(task);
        notificationService.notifyAll("Nová úloha: " + saved.getTitle());
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> update(@PathVariable Long id, @RequestBody Task payload) {
        return taskRepository.findById(id)
                .map(task -> {
                    task.setTitle(payload.getTitle());
                    task.setDescription(payload.getDescription());
                    task.setStatus(payload.getStatus());
                    Task saved = taskRepository.save(task);
                    notificationService.notifyAll("Aktualizovaná úloha: " + saved.getTitle());
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
