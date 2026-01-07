package com.project.fcm.event_service.search;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;

import com.project.fcm.event_service.dtos.responses.EventOrganizerResponse;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
@Document(indexName = "events")
public class EventSearchDocument {
    @Id
    private String id;
    @Field(type = FieldType.Keyword)
    private String name;

    @Field(type = FieldType.Keyword)
    private String introduction;

    @Field(type = FieldType.Keyword)
    private String content;

    @Field(type = FieldType.Date, format = DateFormat.date)
    private LocalDate startDate;

    @Field(type = FieldType.Date, format = DateFormat.date)
    private LocalDate endDate;

    private String status;
    private String createdBy;
    private String eventType;
    private Double budget;
    private String plan;
    private String location;
    private String signatureUrl;

    private List<String> images;
    private List<EventOrganizerResponse> organizers;
    private String note;
}
