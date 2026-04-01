package com.project.fcm.form_service.dtos.requests;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
public class FormAnswerRecordRequest {

    private UUID formId;
    private List<FormAnswerRequest> answers;

    @Data
    @NoArgsConstructor
    public static class FormAnswerRequest {
        private UUID questionId;
        private String value;
    }
}
