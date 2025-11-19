package com.project.fcm.form_service.dtos.responses;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class FormAnswerRecordResponse {

    private UUID id;
    private UUID formId;
    private UUID userId;
    private String status;
    private List<FormAnswerResponse> answers;
}
