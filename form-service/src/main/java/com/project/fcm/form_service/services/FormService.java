package com.project.fcm.form_service.services;

import com.project.fcm.form_service.dtos.requests.FormCreateRequest;
import com.project.fcm.form_service.dtos.responses.FormResponse;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FormService {

    /** ------------------ CREATE CHUNG ------------------ */
    FormResponse createForm(FormCreateRequest request, UUID createdBy);

    FormResponse approveReport(UUID formId);

    FormResponse rejectReport(UUID formId);

    /** ------------------ GET / UPDATE / DELETE ------------------ */
    FormResponse getFormById(UUID formId);

    FormResponse updateForm(UUID formId, FormCreateRequest request);

    void deleteForm(UUID formId);

    Page<FormResponse> getAll(
            String search,
            String status,
            String clubId,
            String type,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable);

    /** ------------------ HELPERS CHO FEEDBACK / REPORT ------------------ */

    // Tạo Event Feedback → chỉ gọi createForm sau khi check event/club/president
    FormResponse createEventFeedback(UUID eventId);

    // Tạo Club Feedback → chỉ gọi createForm sau khi check club/president
    FormResponse createClubFeedback(UUID clubId);

    // Tạo Post Report → chỉ gọi createForm, targetId = postId
    FormResponse createPostReport(UUID postId);

    /** ------------------ GET TEMPLATE ------------------ */
    FormResponse getClubFeedbackTemplate();

    FormResponse getEventFeedbackTemplate();

    FormResponse getReportTemplate();

    List<FormResponse> getClubReport();
}
