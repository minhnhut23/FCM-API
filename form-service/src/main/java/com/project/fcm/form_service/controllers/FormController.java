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

import java.util.List;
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
    public Page<FormResponse> getForms(
            @RequestParam(required = false) UUID createdBy,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return formService.getForms(createdBy, status, keyword, pageable);
    }

    @PutMapping("/{formId}")
    public FormResponse updateForm(@PathVariable UUID formId, @RequestBody FormCreateRequest request) {
        return formService.updateForm(formId, request);
    }

    @DeleteMapping("/{formId}")
    public void deleteForm(@PathVariable UUID formId) {
        formService.deleteForm(formId);
    }
}
