package com.example.server.web;

import com.example.server.model.GroupEntity;
import com.example.server.model.Resource;
import com.example.server.repository.GroupRepository;
import com.example.server.repository.ResourceRepository;
import com.example.server.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {
    private final ResourceRepository resourceRepository;
    private final GroupRepository groupRepository;
    private final NotificationService notificationService;

    public ResourceController(ResourceRepository resourceRepository, GroupRepository groupRepository, NotificationService notificationService) {
        this.resourceRepository = resourceRepository;
        this.groupRepository = groupRepository;
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<Resource> all(@RequestParam(value = "groupId", required = false) Long groupId) {
        if (groupId == null) {
            return resourceRepository.findAll();
        }
        Optional<GroupEntity> group = groupRepository.findById(groupId);
        return group.map(resourceRepository::findByGroupEntity).orElse(List.of());
    }

    @PostMapping
    public ResponseEntity<Resource> create(@RequestBody Resource resource) {
        if (resource.getGroupEntity() != null && resource.getGroupEntity().getId() != null) {
            groupRepository.findById(resource.getGroupEntity().getId()).ifPresent(resource::setGroupEntity);
        }
        Resource saved = resourceRepository.save(resource);
        notificationService.notifyAll("Nový materiál: " + saved.getName());
        return ResponseEntity.ok(saved);
    }
}
