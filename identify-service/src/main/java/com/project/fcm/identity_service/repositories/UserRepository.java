package com.project.fcm.identity_service.repositories;

import com.project.fcm.identity_service.models.Role;
import com.project.fcm.identity_service.models.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    Page<User> findByRole_NameAndNameContainingIgnoreCaseOrRole_NameAndCodeContainingIgnoreCaseOrRole_NameAndEmailContainingIgnoreCase(
            String role1, String name,
            String role2, String code,
            String role3, String email,
            Pageable pageable);

    Boolean existsByEmail(String email);

    Boolean existsByEmailAndName(String email, String name);

    Boolean existsByCodeAndName(String code, String name);

    List<User> findByRole(Role role);

    Page<User> findByRole(Optional<Role> role, Pageable pageable);

}
