package com.project.fcm.event_service.search;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventSearchRepository
                extends ElasticsearchRepository<EventSearchDocument, String> {

        // Search text
        List<EventSearchDocument> findByNameContainingIgnoreCaseOrIntroductionContainingIgnoreCase(String name,
                        String intro);

        // Filter theo thời gian
        List<EventSearchDocument> findByStartDateBetweenOrEndDateBetween(LocalDate startFrom, LocalDate startTo,
                        LocalDate endFrom, LocalDate endTo);

        // Filter theo trạng thái
        List<EventSearchDocument> findByStatus(String status);
}
