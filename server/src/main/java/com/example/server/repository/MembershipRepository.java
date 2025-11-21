package com.example.server.repository;

import com.example.server.model.GroupEntity;
import com.example.server.model.Membership;
import com.example.server.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MembershipRepository extends JpaRepository<Membership, Long> {
    List<Membership> findByUser(User user);
    List<Membership> findByGroupEntity(GroupEntity groupEntity);
}
