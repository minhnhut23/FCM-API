package com.project.fcm.event_service.search;

import com.project.fcm.event_service.dtos.responses.EventResponse;

import java.time.LocalDate;
import java.util.*;

public interface EventSearchService {

    List<EventResponse> searchAndFilter(String keyword, String status,
            LocalDate fromDate, LocalDate toDate);
}
