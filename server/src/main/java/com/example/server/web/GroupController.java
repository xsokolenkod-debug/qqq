package com.example.server.web;

import com.example.server.model.GroupEntity;
import com.example.server.repository.GroupRepository;
import com.example.server.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {
    private final GroupRepository groupRepository;
    private final NotificationService notificationService;

    public GroupController(GroupRepository groupRepository, NotificationService notificationService) {
        this.groupRepository = groupRepository;
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<GroupEntity> all() {
        return groupRepository.findAll();
    }

    @PostMapping
    public GroupEntity create(@RequestBody GroupEntity groupEntity) {
        GroupEntity saved = groupRepository.save(groupEntity);
        notificationService.notifyAll("Nová skupina: " + saved.getName());
        return saved;
    }

    @PutMapping("/{id}")
    public ResponseEntity<GroupEntity> update(@PathVariable Long id, @RequestBody GroupEntity payload) {
        return groupRepository.findById(id)
                .map(group -> {
                    group.setName(payload.getName());
                    group.setDescription(payload.getDescription());
                    GroupEntity saved = groupRepository.save(group);
                    notificationService.notifyAll("Aktualizovaná skupina: " + saved.getName());
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (groupRepository.existsById(id)) {
            groupRepository.deleteById(id);
            notificationService.notifyAll("Skupina zmazaná: " + id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
