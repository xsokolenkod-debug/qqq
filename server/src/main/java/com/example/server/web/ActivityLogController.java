package com.example.server.web;

import com.example.server.model.ActivityLog;
import com.example.server.repository.ActivityLogRepository;
import com.example.server.repository.GroupRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
public class ActivityLogController {
    private final ActivityLogRepository activityLogRepository;
    private final GroupRepository groupRepository;

    public ActivityLogController(ActivityLogRepository activityLogRepository, GroupRepository groupRepository) {
        this.activityLogRepository = activityLogRepository;
        this.groupRepository = groupRepository;
    }

    @GetMapping
    public List<ActivityLog> all(@RequestParam(value = "groupId", required = false) Long groupId) {
        if (groupId == null) {
            return activityLogRepository.findAll();
        }
        return groupRepository.findById(groupId)
                .map(activityLogRepository::findByGroupEntity)
                .orElse(List.of());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActivityLog> byId(@PathVariable Long id) {
        return activityLogRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
