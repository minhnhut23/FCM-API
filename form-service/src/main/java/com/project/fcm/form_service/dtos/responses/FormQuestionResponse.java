package com.project.fcm.form_service.dtos.responses;

import com.project.fcm.form_service.models.enums.QuestionType;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class FormQuestionResponse {

    private UUID id;
    private String question;
    private QuestionType type;
    private String options;
    private Integer orderIndex;
}
