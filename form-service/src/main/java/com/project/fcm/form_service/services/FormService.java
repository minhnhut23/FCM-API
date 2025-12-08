package com.project.fcm.form_service.services;

import com.project.fcm.form_service.dtos.requests.FormCreateRequest;
import com.project.fcm.form_service.dtos.responses.FormResponse;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FormService {

    FormResponse createForm(FormCreateRequest request, UUID createdBy);

    FormResponse getFormById(UUID formId);

    FormResponse updateForm(UUID formId, FormCreateRequest request);

    void deleteForm(UUID formId);

    Page<FormResponse> getAll(String search, String status, String clubId, String type, LocalDateTime from,
            LocalDateTime to, Pageable pageable);

    // ==================================
    FormResponse createFeedbackFormForEvent(UUID eventId, FormCreateRequest request);

    FormResponse getClubFeedbackTemplate();

    FormResponse getEventFeedbackTemplate();

    FormResponse getReportTemplate();

}
