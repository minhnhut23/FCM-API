package com.project.fcm.form_service.dtos.responses;

import com.project.fcm.form_service.models.enums.FormStatus;
import com.project.fcm.form_service.models.enums.FormType;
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
    private FormType type;
    private UUID createdBy;
    private UUID clubId;
    private UUID targetId;
    private List<FormQuestionResponse> questions;
}
