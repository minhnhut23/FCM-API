package com.project.fcm.form_service.controllers;

import com.project.fcm.form_service.dtos.requests.FormCreateRequest;
import com.project.fcm.form_service.dtos.responses.FormResponse;
import com.project.fcm.form_service.services.FormService;
import com.project.fcm.form_service.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@RestController
@RequestMapping("/forms")
@RequiredArgsConstructor
public class FormController {

    private final FormService formService;

    @PostMapping
    public FormResponse createForm(@RequestBody FormCreateRequest request) {
        UUID createdBy = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));
        return formService.createForm(request, createdBy);
    }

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
            @RequestParam(required = false, defaultValue = "all") String clubId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            Pageable pageable) {

        LocalDateTime fromLdt = (from != null && !from.isBlank())
                ? LocalDate.parse(from).atStartOfDay()
                : null;
        LocalDateTime toLdt = (to != null && !to.isBlank())
                ? LocalDate.parse(to).atTime(LocalTime.MAX)
                : null;

        return formService.getAll(search, status, clubId, type, fromLdt, toLdt, pageable);
    }

    @GetMapping("/club/{clubId}")
    public Page<FormResponse> getFormsByClub(
            @PathVariable UUID clubId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            Pageable pageable) {

        LocalDateTime fromLdt = (from != null && !from.isBlank())
                ? LocalDate.parse(from).atStartOfDay()
                : null;
        LocalDateTime toLdt = (to != null && !to.isBlank())
                ? LocalDate.parse(to).atTime(LocalTime.MAX)
                : null;

        return formService.getAll(search, status, clubId.toString(), type, fromLdt, toLdt, pageable);
    }

    @PutMapping("/{formId}")
    public FormResponse updateForm(@PathVariable UUID formId, @RequestBody FormCreateRequest request) {
        return formService.updateForm(formId, request);
    }

    @DeleteMapping("/{formId}")
    public void deleteForm(@PathVariable UUID formId) {
        formService.deleteForm(formId);
    }

    /** ------------------ HELPERS / SPECIAL FORMS ------------------ */

    // Tạo Event Feedback
    @PostMapping("/events/{eventId}/feedback-form")
    public FormResponse createEventFeedbackForm(
            @PathVariable UUID eventId,
            @RequestBody(required = false) FormCreateRequest request) {

        return formService.createEventFeedback(eventId);
    }

    // Tạo Club Feedback
    @PostMapping("/clubs/{clubId}/feedback-form")
    public FormResponse createClubFeedbackForm(
            @PathVariable UUID clubId,
            @RequestBody(required = false) FormCreateRequest request) {

        return formService.createClubFeedback(clubId);
    }

    // Tạo Post Report
    @PostMapping("/posts/{postId}/report")
    public FormResponse createPostReportForm(
            @PathVariable UUID postId,
            @RequestBody(required = false) FormCreateRequest request) {

        return formService.createPostReport(postId);
    }
}
