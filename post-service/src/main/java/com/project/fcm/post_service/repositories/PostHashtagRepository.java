package com.project.fcm.post_service.repositories;

import com.project.fcm.post_service.models.Post;
import com.project.fcm.post_service.models.PostHashtag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PostHashtagRepository extends JpaRepository<PostHashtag, UUID> {
    List<PostHashtag> findAllByHashtag_NameIgnoreCase(String name);
    void deleteAllByPost(Post post);

}
