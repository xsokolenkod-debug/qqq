package com.example.server.repository;

import com.example.server.model.ActivityLog;
import com.example.server.model.GroupEntity;
import com.example.server.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findByActor(User actor);
    List<ActivityLog> findByGroupEntity(GroupEntity groupEntity);
}
