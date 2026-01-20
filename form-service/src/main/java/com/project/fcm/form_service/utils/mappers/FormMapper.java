package com.project.fcm.form_service.utils.mappers;

import com.project.fcm.form_service.dtos.requests.FormCreateRequest;
import com.project.fcm.form_service.dtos.responses.FormQuestionResponse;
import com.project.fcm.form_service.dtos.responses.FormResponse;
import com.project.fcm.form_service.models.Form;
import com.project.fcm.form_service.models.enums.FormType;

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
                        .toList();

        return FormResponse.builder()
                .id(form.getId())
                .title(form.getTitle())
                .description(form.getDescription())
                .type(form.getType())
                .status(form.getStatus())
                .createdBy(form.getCreatedBy())
                .clubId(form.getClubId())
                .targetId(
                        form.getType() == FormType.REPORT
                                ? form.getTargetId()
                                : null)
                .questions(questionResponses)
                .build();
    }

    public static FormResponse toBasicResponse(Form form) {
        if (form == null)
            return null;

        return FormResponse.builder()
                .id(form.getId())
                .title(form.getTitle())
                .description(form.getDescription())
                .type(form.getType() != null ? form.getType() : null)
                .status(form.getStatus() != null ? form.getStatus() : null)
                .createdBy(form.getCreatedBy())
                .clubId(form.getClubId())
                .targetId(form.getTargetId())
                .questions(List.of())
                .build();
    }

    public static Form fromRequest(FormCreateRequest request, UUID createdBy) {
        return Form.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .type(request.getType() != null ? Enum.valueOf(com.project.fcm.form_service.models.enums.FormType.class,
                        request.getType().toUpperCase()) : null)
                .status(com.project.fcm.form_service.models.enums.FormStatus.DRAFT) // mặc định
                .createdBy(createdBy)
                .clubId(request.getClubId())
                .targetId(request.getTargetId())
                .build();
    }
}
