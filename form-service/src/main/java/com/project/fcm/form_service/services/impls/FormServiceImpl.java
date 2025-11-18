package com.project.fcm.form_service.services.impls;

import com.project.fcm.form_service.dtos.requests.FormCreateRequest;
import com.project.fcm.form_service.dtos.responses.FormResponse;
import com.project.fcm.form_service.models.Form;
import com.project.fcm.form_service.models.enums.FormStatus;
import com.project.fcm.form_service.repositories.FormRepository;
import com.project.fcm.form_service.services.FormPermissionService;
import com.project.fcm.form_service.services.FormQuestionService;
import com.project.fcm.form_service.services.FormService;
import com.project.fcm.form_service.utils.mappers.FormMapper;
import com.project.fcm.form_service.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FormServiceImpl implements FormService {

    private final FormRepository formRepository;
    private final FormQuestionService questionService;
    private final FormPermissionService permissionService;

    @Override
    @Transactional
    public FormResponse createForm(FormCreateRequest request, UUID createdBy) {
        // Lấy role hiện tại
        String localRole = SecurityUtil.getCurrentUserRole();

        // Check permission
        boolean allowed = permissionService.canCreateForm(createdBy, request.getClubId(), localRole);
        if (!allowed) {
            throw new RuntimeException("User does not have permission to create this form");
        }

        // Map request → entity
        Form savedForm = formRepository.save(FormMapper.fromRequest(request, createdBy));

        // Lưu câu hỏi thông qua service
        if (request.getQuestions() != null && !request.getQuestions().isEmpty()) {
            savedForm.setQuestions(questionService.createQuestions(savedForm.getId(), request.getQuestions()));
        }

        return FormMapper.toResponse(savedForm);
    }

    @Override
    @Transactional
    public FormResponse updateForm(UUID formId, FormCreateRequest request) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new RuntimeException("Form not found"));

        String localRole = SecurityUtil.getCurrentUserRole();

        boolean allowed = permissionService.canCreateForm(form.getCreatedBy(), request.getClubId(), localRole);
        if (!allowed) {
            throw new RuntimeException("User does not have permission to update this form");
        }

        form.setTitle(request.getTitle());
        form.setDescription(request.getDescription());
        form.setStatus(request.getStatus());
        formRepository.save(form);

        if (request.getQuestions() != null) {
            form.setQuestions(questionService.updateQuestions(formId, request.getQuestions()));
        }

        return FormMapper.toResponse(form);
    }

    @Override
    @Transactional
    public void deleteForm(UUID formId) {
        formRepository.deleteById(formId);
    }

    @Override
    public Page<FormResponse> getForms(UUID createdBy, String status, String keyword, Pageable pageable) {
        FormStatus formStatus = status == null ? null : FormStatus.valueOf(status.toUpperCase());
        Page<Form> forms = formRepository.searchForms(createdBy, formStatus,
                keyword == null ? null : keyword.toLowerCase(), pageable);
        return forms.map(FormMapper::toResponse);
    }

    @Override
    public FormResponse getFormById(UUID formId) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new RuntimeException("Form not found"));

        return FormMapper.toResponse(form);
    }

}
