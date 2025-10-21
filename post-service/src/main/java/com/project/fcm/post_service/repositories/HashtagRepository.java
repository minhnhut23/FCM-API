package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.Hashtag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HashtagRepository extends JpaRepository<Hashtag, UUID> {
    Optional<Hashtag> findByNameIgnoreCase(String name);
    List<Hashtag> findAllByNameInIgnoreCase(List<String> names);

}
