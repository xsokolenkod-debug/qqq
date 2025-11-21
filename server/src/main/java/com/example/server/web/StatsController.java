package com.example.server.web;

import com.example.server.model.Task;
import com.example.server.repository.GroupRepository;
import com.example.server.repository.TaskRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final TaskRepository taskRepository;
    private final GroupRepository groupRepository;

    public StatsController(TaskRepository taskRepository, GroupRepository groupRepository) {
        this.taskRepository = taskRepository;
        this.groupRepository = groupRepository;
    }

    @GetMapping
    public Map<String, Object> stats() {
        Map<Task.Status, Long> perStatus = taskRepository.findAll().stream()
                .collect(Collectors.groupingBy(Task::getStatus, Collectors.counting()));
        return Map.of(
                "groups", groupRepository.count(),
                "tasks", taskRepository.count(),
                "status", perStatus
        );
    }
}
