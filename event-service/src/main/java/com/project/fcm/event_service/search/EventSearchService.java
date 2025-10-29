package com.project.fcm.event_service.search;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventSearchService {

    private final EventSearchRepository repository;

    public List<EventSearchDocument> searchAndFilter(
            String keyword,
            String status,
            LocalDate fromDate,
            LocalDate toDate,
            List<UUID> organizerIds) {
        List<EventSearchDocument> results = new ArrayList<>();

        // 1️⃣ Search theo text
        if (keyword != null && !keyword.isBlank()) {
            results.addAll(
                    repository.findByNameContainingIgnoreCaseOrIntroductionContainingIgnoreCase(keyword, keyword));
        } else {
            repository.findAll().forEach(results::add);
        }

        // 2️⃣ Filter theo trạng thái
        if (status != null && !status.isBlank()) {
            results = results.stream()
                    .filter(e -> e.getStatus() != null && e.getStatus().equalsIgnoreCase(status))
                    .collect(Collectors.toList());
        }

        // 3️⃣ Filter theo khoảng thời gian (sự kiện diễn ra)
        if (fromDate != null && toDate != null) {
            results = results.stream()
                    .filter(e -> e.getStartDate() != null && e.getEndDate() != null &&
                            !(e.getEndDate().isBefore(fromDate) || e.getStartDate().isAfter(toDate)))
                    .collect(Collectors.toList());
        }

        // 4️⃣ Filter theo danh sách CLB tổ chức
        if (organizerIds != null && !organizerIds.isEmpty()) {
            results = results.stream()
                    .filter(e -> e.getOrganizerIds() != null &&
                            e.getOrganizerIds().stream().anyMatch(organizerIds::contains))
                    .collect(Collectors.toList());
        }

        return results;
    }
}
