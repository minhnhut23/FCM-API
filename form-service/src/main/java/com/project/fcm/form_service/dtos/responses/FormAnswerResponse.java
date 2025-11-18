package com.project.fcm.form_service.dtos.responses;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class FormAnswerItemResponse {

    private UUID id;
    private UUID questionId;
    private String value;
}
