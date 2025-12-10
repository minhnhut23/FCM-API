package com.project.fcm.event_service.dtos.requests;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventCreateRequest {
    private String name;
    private String introduction;
    private String content;

    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private UUID createdBy;
    private List<UUID> locationIds;
    private List<UUID> organizerIds;

    private List<MultipartFile> images; // file ảnh
    private String plan;
    private String reason;
    private Double budget;
    private MultipartFile planFile; // file plan
}