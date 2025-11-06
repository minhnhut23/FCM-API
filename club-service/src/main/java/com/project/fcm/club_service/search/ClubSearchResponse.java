package com.project.fcm.club_service.search;

import com.project.fcm.club_service.models.enums.ClubStatus;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Document(indexName = "clubs") // index trong Elasticsearch
public class ClubSearchResponse {
    @Id
    private UUID id;
    private String name;
    private String introduction;
    private ClubStatus status;
    private int numberOfMember;
    private int numberOfFollower;
    private String avatarURL;
    private String backgroundURL;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
