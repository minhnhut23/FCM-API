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

    private final FormService formService;

    // @GetMapping("/club-feedback")
    // public FormResponse getClubFeedbackTemplate() {
    // return formService.getClubFeedbackTemplate();
    // }

    // @GetMapping("/event-feedback")
    // public FormResponse getEventFeedbackTemplate() {
    // return formService.getEventFeedbackTemplate();
    // }

    @GetMapping("/report")
    public FormResponse getReportTemplate() {
        return formService.getReportTemplate();
    }

    @GetMapping("/club-report")
    public List<FormResponse> getClubReportTemplates() {
        return formService.getClubReportTemplates();
    }
}
