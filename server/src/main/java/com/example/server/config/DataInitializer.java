package com.example.server.config;

import com.example.server.model.*;
import com.example.server.repository.*;
import com.example.server.service.AuthService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {
    private final AuthService authService;
    private final GroupRepository groupRepository;
    private final MembershipRepository membershipRepository;
    private final TaskRepository taskRepository;
    private final ResourceRepository resourceRepository;
    private final ActivityLogRepository activityLogRepository;

    public DataInitializer(AuthService authService, GroupRepository groupRepository, MembershipRepository membershipRepository, TaskRepository taskRepository, ResourceRepository resourceRepository, ActivityLogRepository activityLogRepository) {
        this.authService = authService;
        this.groupRepository = groupRepository;
        this.membershipRepository = membershipRepository;
        this.taskRepository = taskRepository;
        this.resourceRepository = resourceRepository;
        this.activityLogRepository = activityLogRepository;
    }

    @PostConstruct
    public void seed() {
        if (groupRepository.count() > 0) {
            return;
        }
        User owner = authService.register("demo", "demo", "Demo Owner");
        GroupEntity group = groupRepository.save(new GroupEntity("Demo Group", "Ukážkový tím"));
        membershipRepository.save(new Membership(owner, group, Membership.Role.OWNER));
        Task backlog = taskRepository.save(new Task("Prvá úloha", "Skontroluj backlog", group, owner));
        Task ideas = taskRepository.save(new Task("Druhá úloha", "Pridaj ďalšie nápady", group, null));
        Resource resource = resourceRepository.save(new Resource("Zdieľaný dokument", "https://example.com/doc", "Nápady pre sprint", group));
        activityLogRepository.save(new ActivityLog(owner, group, "CREATE", "GROUP", group.getId(), "Vytvorená ukážková skupina"));
        activityLogRepository.save(new ActivityLog(owner, group, "CREATE", "TASK", backlog.getId(), "Založená úloha backlog"));
        activityLogRepository.save(new ActivityLog(owner, group, "CREATE", "TASK", ideas.getId(), "Založená úloha na nápady"));
        activityLogRepository.save(new ActivityLog(owner, group, "CREATE", "RESOURCE", resource.getId(), "Pridaný zdielaný dokument"));
    }
}
