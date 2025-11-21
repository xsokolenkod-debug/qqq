package com.example.server.web;

import com.example.server.model.GroupEntity;
import com.example.server.model.Membership;
import com.example.server.model.User;
import com.example.server.repository.GroupRepository;
import com.example.server.repository.MembershipRepository;
import com.example.server.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memberships")
public class MembershipController {
    private final MembershipRepository membershipRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    public MembershipController(MembershipRepository membershipRepository, GroupRepository groupRepository, UserRepository userRepository) {
        this.membershipRepository = membershipRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Membership> all() {
        return membershipRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Membership> create(@RequestBody Membership membership) {
        if (membership.getGroupEntity() != null && membership.getGroupEntity().getId() != null) {
            groupRepository.findById(membership.getGroupEntity().getId()).ifPresent(membership::setGroupEntity);
        }
        if (membership.getUser() != null && membership.getUser().getId() != null) {
            userRepository.findById(membership.getUser().getId()).ifPresent(membership::setUser);
        }
        return ResponseEntity.ok(membershipRepository.save(membership));
    }
}
