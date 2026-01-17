package com.project.fcm.event_service.dtos.responses;

import java.util.List;

import lombok.Data;

@Data
public class PageDto<T> {
    private List<T> content;
    private int number;
    private int size;
    private long totalElements;
    private int totalPages;
}
