package com.project.fcm.form_service.controllers;

import com.project.fcm.form_service.dtos.requests.FormCreateRequest;
import com.project.fcm.form_service.dtos.responses.FormResponse;
import com.project.fcm.form_service.services.FormService;
import com.project.fcm.form_service.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Sort;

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
            @RequestParam(required = false) String from, // yyyy-MM-dd
            @RequestParam(required = false) String to, // yyyy-MM-dd
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                direction.equalsIgnoreCase("desc") ? Sort.by(sort).descending() : Sort.by(sort).ascending());
        LocalDateTime fromLdt = (from != null && !from.isBlank())
                ? LocalDate.parse(from).atStartOfDay()
                : null;
        LocalDateTime toLdt = (to != null && !to.isBlank())
                ? LocalDate.parse(to).atTime(LocalTime.MAX)
                : null;

        return formService.getAll(search, status, clubId, type, fromLdt, toLdt, pageable);
    }

    @PutMapping("/{formId}")
    public FormResponse updateForm(@PathVariable UUID formId, @RequestBody FormCreateRequest request) {
        return formService.updateForm(formId, request);
    }

    @DeleteMapping("/{formId}")
    public void deleteForm(@PathVariable UUID formId) {
        formService.deleteForm(formId);
    }

    @PostMapping("/events/{eventId}/feedback-form")
    public FormResponse createFeedbackForm(
            @PathVariable UUID eventId,
            @RequestBody FormCreateRequest request) {

        return formService.createFeedbackFormForEvent(eventId, request);
    }

}
