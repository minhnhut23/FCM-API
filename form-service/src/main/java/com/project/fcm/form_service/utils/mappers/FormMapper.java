package com.project.fcm.form_service.utils.mappers;

import com.project.fcm.form_service.dtos.requests.FormCreateRequest;
import com.project.fcm.form_service.dtos.responses.FormQuestionResponse;
import com.project.fcm.form_service.dtos.responses.FormResponse;
import com.project.fcm.form_service.models.Form;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class FormMapper {

    public static FormResponse toResponse(Form form) {
        if (form == null)
            return null;

        List<FormQuestionResponse> questionResponses = form.getQuestions() == null
                ? List.of()
                : form.getQuestions().stream()
                        .map(FormQuestionMapper::toResponse)
                        .collect(Collectors.toList());

        return FormResponse.builder()
                .id(form.getId())
                .title(form.getTitle())
                .description(form.getDescription())
                .status(form.getStatus())
                .createdBy(form.getCreatedBy())
                .questions(questionResponses)
                .build();
    }

    public static Form fromRequest(FormCreateRequest request, UUID createdBy) {
        return Form.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus())
                .createdBy(createdBy)
                .clubId(request.getClubId()) // nếu có form thuộc CLB
                .build();
    }

}
