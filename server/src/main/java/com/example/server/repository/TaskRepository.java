package com.example.server.repository;

import com.example.server.model.GroupEntity;
import com.example.server.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByGroupEntity(GroupEntity groupEntity);
}
