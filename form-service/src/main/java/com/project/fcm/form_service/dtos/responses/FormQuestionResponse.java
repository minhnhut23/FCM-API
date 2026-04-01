package com.project.fcm.form_service.dtos.responses;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class FormQuestionResponse {
    private UUID id;
    private String question;
    private String type;
    private List<String> options;
    private Integer orderIndex;
    private boolean required;
}
