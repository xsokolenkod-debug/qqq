package com.example.server.repository;

import com.example.server.model.GroupEntity;
import com.example.server.model.Resource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
    List<Resource> findByGroupEntity(GroupEntity groupEntity);
}
