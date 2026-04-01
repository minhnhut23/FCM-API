package com.project.fcm.form_service.utils.mappers;

import com.project.fcm.form_service.dtos.responses.FormQuestionResponse;
import com.project.fcm.form_service.models.FormQuestion;

public class FormQuestionMapper {
    public static FormQuestionResponse toResponse(FormQuestion question) {
        if (question == null)
            return null;

        return FormQuestionResponse.builder()
                .id(question.getId())
                .question(question.getQuestion())
                .type(question.getType().name())
                .options(question.getOptions())
                .orderIndex(question.getOrderIndex())
                .required(question.isRequired())
                .build();
    }
}
