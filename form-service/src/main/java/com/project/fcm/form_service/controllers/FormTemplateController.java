package com.project.fcm.form_service.controllers;

import com.project.fcm.form_service.dtos.responses.FormResponse;
import com.project.fcm.form_service.services.FormService;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/forms/templates")
@RequiredArgsConstructor
public class FormTemplateController {

    private final FormService templateService;

    // Lấy chi tiết form mẫu CLUB_FEEDBACK
    @GetMapping("/club-feedback")
    public FormResponse getClubFeedbackTemplate() {
        return templateService.getClubFeedbackTemplate();

    }

    @GetMapping("/event-feedback")
    public FormResponse getEventFeedbackTemplate() {
        return templateService.getEventFeedbackTemplate();
    }

    @GetMapping("/report")
    public FormResponse getReportTemplate() {
        return templateService.getReportTemplate();
    }

    @GetMapping("/club-report")
    public List<FormResponse> getClubReportTemplate() {
        return templateService.getClubReport();
    }
}
