package com.project.fcm.club_service.search;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ClubSearchRepository extends ElasticsearchRepository<ClubSearchResponse, UUID> {
    List<ClubSearchResponse> findByNameContainingIgnoreCase(String keyword);

    List<ClubSearchResponse> findByIntroductionContainingIgnoreCase(String keyword);
}
