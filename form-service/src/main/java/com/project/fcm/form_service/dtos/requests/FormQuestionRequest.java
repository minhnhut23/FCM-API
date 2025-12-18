package com.project.fcm.form_service.dtos.requests;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FormQuestionRequest {
    private String question;
    private String type;
    private List<String> options;
    private Integer orderIndex;
    private boolean required = true; 
}
