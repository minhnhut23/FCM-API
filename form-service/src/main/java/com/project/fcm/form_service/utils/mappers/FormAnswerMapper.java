package com.project.fcm.form_service.utils.mappers;

import com.project.fcm.form_service.dtos.responses.FormAnswerRecordResponse;
import com.project.fcm.form_service.dtos.responses.FormAnswerResponse;
import com.project.fcm.form_service.models.FormAnswer;
import com.project.fcm.form_service.models.FormAnswerRecord;

import java.util.List;
import java.util.stream.Collectors;

public class FormAnswerMapper {

    /** Chuyển FormAnswerRecord → Response */
    public static FormAnswerRecordResponse toResponse(FormAnswerRecord record) {
        if (record == null)
            return null;

        List<FormAnswerResponse> items = record.getAnswers().stream()
                .map(FormAnswerMapper::toItemResponse)
                .collect(Collectors.toList());

        return FormAnswerRecordResponse.builder()
                .id(record.getId())
                .formId(record.getForm() != null ? record.getForm().getId() : null)
                .userId(record.getUserId())
                .status(record.getStatus())
                .answers(items)
                .build();
    }

    /** Chuyển FormAnswer → Response */
    public static FormAnswerResponse toItemResponse(FormAnswer answer) {
        if (answer == null)
            return null;

        return FormAnswerResponse.builder()
                .id(answer.getId())
                .questionId(answer.getQuestion() != null ? answer.getQuestion().getId() : null)
                .value(answer.getValue())
                .build();
    }
}
