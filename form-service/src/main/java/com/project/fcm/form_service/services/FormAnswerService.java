package com.project.fcm.form_service.services;

import com.project.fcm.form_service.dtos.requests.FormAnswerRecordRequest;
import com.project.fcm.form_service.dtos.responses.FormAnswerRecordResponse;
import com.project.fcm.form_service.dtos.responses.FormAnswerResponse;

import java.util.List;
import java.util.UUID;

public interface FormAnswerService {

    FormAnswerRecordResponse submitAnswer(FormAnswerRecordRequest request);

    List<FormAnswerRecordResponse> getAnswersByFormId(UUID formId);

    List<FormAnswerRecordResponse> getAnswersByUserId(UUID userId);

    FormAnswerRecordResponse getAnswerByFormIdAndUserId(UUID formId, UUID userId);

    FormAnswerRecordResponse updateAnswer(UUID formId, FormAnswerRecordRequest request);

    void deleteAnswer(UUID recordId);

    List<FormAnswerResponse> getAnswersByQuestionId(UUID questionId);

    List<FormAnswerRecordResponse> getEventFeedbackByEventId(UUID eventId);

    boolean hasSubmittedEventFeedback(UUID eventId, UUID userId);

    FormAnswerRecordResponse getEventFeedbackByEventIdAndUserId(
            UUID eventId,
            UUID userId);

}
