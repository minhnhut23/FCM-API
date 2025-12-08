package com.project.fcm.club_service.search;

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
    private String avatarUrl;
    private String backgroundUrl;
}