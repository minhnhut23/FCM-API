package com.project.fcm.form_service.dtos.responses;

import com.project.fcm.form_service.models.enums.FormStatus;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class FormResponse {

    private UUID id;
    private String title;
    private String description;
    private FormStatus status;
    private UUID createdBy;
    private List<FormQuestionResponse> questions;
}
