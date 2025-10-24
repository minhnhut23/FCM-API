package com.project.fcm.event_service.search;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Data
@Document(indexName = "events") // tên index trong Elasticsearch
public class EventSearchDocument {
    @Id
    private UUID id;

    private String name;
    private String introduction;

    // Thời gian
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;

    // Danh sách ban tổ chức (UUID hoặc tên)
    private List<UUID> organizerIds;

    // Trạng thái
    private String status;
}
