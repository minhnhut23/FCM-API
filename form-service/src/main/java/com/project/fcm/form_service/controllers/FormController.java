package com.project.fcm.form_service.controllers;

import com.project.fcm.form_service.dtos.requests.FormAnswerRecordRequest;
import com.project.fcm.form_service.dtos.requests.FormCreateRequest;
import com.project.fcm.form_service.dtos.responses.FormResponse;
import com.project.fcm.form_service.services.FormService;
import com.project.fcm.form_service.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/forms")
@RequiredArgsConstructor
public class FormController {

    private final FormService formService;

    // @PostMapping
    // public FormResponse createForm(@RequestBody FormCreateRequest request) {
    // UUID createdBy = SecurityUtil.getCurrentUserId()
    // .orElseThrow(() -> new RuntimeException("User not authenticated"));
    // return formService.createForm(request, createdBy);
    // }

    @PostMapping("/{formId}/approve")
    public FormResponse approveReport(@PathVariable UUID formId) {
        return formService.approveReport(formId);
    }

    @PostMapping("/{formId}/reject")
    public FormResponse rejectReport(@PathVariable UUID formId) {
        return formService.rejectReport(formId);
    }

    /** ------------------ GET / UPDATE / DELETE ------------------ */
    @GetMapping("/{formId}")
    public FormResponse getForm(@PathVariable UUID formId) {
        return formService.getFormById(formId);
    }

    @GetMapping
    public Page<FormResponse> getAllForms(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String clubId,
            @RequestParam(required = false) String type,
            Pageable pageable) {
        return formService.getAll(search, status, clubId, type, pageable);
    }

    @GetMapping("/clubs/{clubId}")
    public Page<FormResponse> getFormsByClub(
            @PathVariable UUID clubId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            Pageable pageable) {
        return formService.getFormsByClub(
                clubId,
                search,
                status,
                type,
                pageable);
    }

    // @PutMapping("/{formId}")
    // public FormResponse updateForm(@PathVariable UUID formId, @RequestBody
    // FormCreateRequest request) {
    // return formService.updateForm(formId, request);
    // }

    // @DeleteMapping("/{formId}")
    // public void deleteForm(@PathVariable UUID formId) {
    // formService.deleteForm(formId);
    // }

    /** ------------------ HELPERS / SPECIAL FORMS ------------------ */

    // // Tạo Event Feedback
    // @PostMapping("/events/{eventId}/feedback-form")
    // public FormResponse createEventFeedbackForm(
    // @PathVariable UUID eventId,
    // @RequestBody(required = false) FormCreateRequest request) {

    // return formService.createEventFeedback(eventId);
    // }

    // // Tạo Club Feedback
    // @PostMapping("/clubs/{clubId}/feedback-form")
    // public FormResponse createClubFeedbackForm(
    // @PathVariable UUID clubId,
    // @RequestBody(required = false) FormCreateRequest request) {

    // return formService.createClubFeedback(clubId);
    // }

    // // Tạo Post Report
    // @PostMapping("/posts/{postId}/report")
    // public FormResponse createPostReportForm(
    // @PathVariable UUID postId,
    // @RequestBody(required = false) FormCreateRequest request) {

    // return formService.createPostReport(postId);
    // }
    @PostMapping("/clubs/{clubId}/feedback")
    public FormResponse createClubFeedbackForm(
            @PathVariable UUID clubId) {

        return formService.createClubFeedbackForm(clubId);
    }

    @PostMapping("/events/{eventId}/feedback")
    public FormResponse createEventFeedbackForm(
            @PathVariable UUID eventId) {
        return formService.createEventFeedbackForm(eventId);
    }

    @PostMapping("/submit")
    public FormResponse submitFormFromTemplate(
            @RequestParam UUID clubId,
            @RequestParam(required = false) UUID targetId,
            @RequestBody FormAnswerRecordRequest answerRequest) {
        return formService.submitFromTemplate(
                clubId,
                targetId,
                answerRequest);
    }

    @GetMapping("/events/{eventId}/feedback")
    public FormResponse getEventFeedbackForm(
            @PathVariable UUID eventId) {
        return formService.getEventFeedbackFormByEventId(eventId);
    }

    @GetMapping("/clubs/{clubId}/feedback")
    public FormResponse getClubFeedbackForm(
            @PathVariable UUID clubId) {
        return formService.getClubFeedbackFormByClubId(clubId);
    }

}
