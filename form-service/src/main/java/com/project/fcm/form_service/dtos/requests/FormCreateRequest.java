package com.project.fcm.form_service.dtos.requests;

import com.project.fcm.form_service.models.enums.FormStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
public class FormCreateRequest {

    private String title;
    private String description;
    private FormStatus status;
    private UUID clubId;
    private List<FormQuestionRequest> questions;

}
