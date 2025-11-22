package com.project.fcm.club_service.search;

import com.project.fcm.club_service.models.enums.ClubStatus;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.util.UUID;
import lombok.Builder;

@Data
@Builder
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
}
