// ================= EventSearchServiceImpl =================
package com.project.fcm.event_service.search;

import com.project.fcm.event_service.dtos.responses.EventResponse;
import com.project.fcm.event_service.repositories.EventRepository;
import com.project.fcm.event_service.utils.mappers.EventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventSearchServiceImpl implements EventSearchService {

    private final ElasticsearchOperations elasticsearchOperations;
    private final EventRepository eventRepository;

    // ================== Init: push toàn bộ DB → ES ==================

    // ================== Search & filter ==================
    @Override
    public List<EventResponse> searchAndFilter(String keyword, String status,
            LocalDate fromDate, LocalDate toDate) {

        // Nếu ES trống, push từ DB
        long count = elasticsearchOperations.count(new CriteriaQuery(new Criteria()), EventSearchDocument.class);
        if (count == 0) {
            List<EventSearchDocument> docs = eventRepository.findAll()
                    .stream()
                    .map(EventMapper::toSearchDocument)
                    .toList();
            docs.forEach(elasticsearchOperations::save);
            System.out.println("✅ Pushed " + docs.size() + " events to Elasticsearch");
        }

        // Lấy tất cả doc từ ES (vì keyword search cũ không support substring)
        List<EventSearchDocument> hits = elasticsearchOperations
                .search(new CriteriaQuery(new Criteria()), EventSearchDocument.class)
                .stream()
                .map(hit -> hit.getContent())
                .toList();

        // Filter bằng Java
        List<EventSearchDocument> filtered = hits.stream()
                .filter(e -> {
                    boolean matchKeyword = true;
                    boolean matchStatus = true;
                    boolean matchDate = true;

                    if (keyword != null && !keyword.isBlank()) {
                        String k = keyword.toLowerCase();
                        matchKeyword = (e.getName() != null && e.getName().toLowerCase().contains(k))
                                || (e.getIntroduction() != null && e.getIntroduction().toLowerCase().contains(k))
                                || (e.getContent() != null && e.getContent().toLowerCase().contains(k));
                    }

                    if (status != null && !status.isBlank()) {
                        matchStatus = status.equalsIgnoreCase(e.getStatus());
                    } else {
                        matchStatus = "ACTIVE".equalsIgnoreCase(e.getStatus());
                    }

                    if (fromDate != null) {
                        matchDate &= e.getStartDate() != null && !e.getStartDate().isBefore(fromDate);
                    }
                    if (toDate != null) {
                        matchDate &= e.getEndDate() != null && !e.getEndDate().isAfter(toDate);
                    }

                    return matchKeyword && matchStatus && matchDate;
                })
                .toList();

        return filtered.stream()
                .map(EventMapper::toResponseFromSearchDocument)
                .toList();
    }

}
