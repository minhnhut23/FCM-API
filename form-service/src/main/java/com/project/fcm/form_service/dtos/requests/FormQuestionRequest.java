package com.project.fcm.form_service.dtos.requests;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FormQuestionRequest {
    private String question;
    private String type; // text, multiple_choice, checkbox...
    private String options; // JSON string hoặc null
    private Integer orderIndex;
}
