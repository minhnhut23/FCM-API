package com.project.fcm.identify_service.repositories;

import com.project.fcm.identify_service.models.Role;
import com.project.fcm.identify_service.models.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Page<User> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name, String code, String email, Pageable pageable);
    Boolean existsByEmail(String email);
    Boolean existsByEmailAndName(String email, String name);
    Boolean existsByCodeAndName(String code, String name);
    List<User> findByRole(Role role);

}
