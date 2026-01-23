package com.project.fcm.form_service.controllers;

import com.project.fcm.form_service.dtos.requests.FormAnswerRecordRequest;
import com.project.fcm.form_service.dtos.responses.FormAnswerRecordResponse;
import com.project.fcm.form_service.services.FormAnswerService;
import com.project.fcm.form_service.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/forms")
@RequiredArgsConstructor
public class FormAnswerController {

    private final FormAnswerService answerService;

    // Submit answer cho form
    @PostMapping("/{formId}/answers")
    public FormAnswerRecordResponse submitAnswer(
            @RequestBody FormAnswerRecordRequest request) {
        return answerService.submitAnswer(request);
    }

    @GetMapping("/{formId}/answers")
    public List<FormAnswerRecordResponse> getAnswersByForm(@PathVariable UUID formId) {
        return answerService.getAnswersByFormId(formId);
    }

    @GetMapping("/{formId}/answers/current")
    public FormAnswerRecordResponse getAnswerByFormAndCurrentUser(@PathVariable UUID formId) {
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));
        return answerService.getAnswerByFormIdAndUserId(formId, userId);
    }

    @GetMapping("/{formId}/answers/user/{userId}")
    public FormAnswerRecordResponse getAnswerByFormAndUser(
            @PathVariable UUID formId,
            @PathVariable UUID userId) {
        return answerService.getAnswerByFormIdAndUserId(formId, userId);
    }

    @DeleteMapping("/answers/{answerId}")
    public void deleteAnswer(@PathVariable UUID answerId) {
        answerService.deleteAnswer(answerId);
    }

    @PutMapping("/{formId}/answers")
    public FormAnswerRecordResponse updateAnswer(
            @PathVariable UUID formId,
            @RequestBody FormAnswerRecordRequest request) {
        return answerService.updateAnswer(formId, request);
    }

    @GetMapping("/events/{eventId}/feedback/all")
    public List<FormAnswerRecordResponse> getEventFeedbackList(
            @PathVariable UUID eventId) {
        return answerService.getEventFeedbackByEventId(eventId);
    }

    @GetMapping("/events/{eventId}/feedbacks/check")
    public boolean hasSubmittedEventFeedback(@PathVariable UUID eventId) {
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));
        return answerService.hasSubmittedEventFeedback(eventId, userId);
    }

    @GetMapping("/events/{eventId}/feedbacks/my")
    public FormAnswerRecordResponse getMyEventFeedback(
            @PathVariable UUID eventId) {

        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));

        return answerService.getEventFeedbackByEventIdAndUserId(eventId, userId);
    }

}
