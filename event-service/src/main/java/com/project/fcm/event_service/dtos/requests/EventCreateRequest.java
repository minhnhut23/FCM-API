package com.project.fcm.event_service.dtos.requests;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventCreateRequest {

    @NotBlank(message = "Event name must not be empty")
    @Size(max = 150, message = "Event name must not exceed 150 characters")
    private String name;

    @NotBlank(message = "Introduction must not be empty")
    private String introduction;

    @NotBlank(message = "Content must not be empty")
    private String content;

    @NotNull(message = "Add member flag is required")
    private Boolean addMember;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    @NotBlank(message = "Location must not be empty")
    private String location;

    @NotNull(message = "Event type is required")
    private String eventType;

    private List<String> organizers;

    private List<MultipartFile> images;

    @PositiveOrZero(message = "Budget must be >= 0")
    private Double budget;

    @NotBlank(message = "Plan must not be empty")
    private String plan;

    @NotNull(message = "Signature file is required")
    private MultipartFile signatureFile;

}
