package com.project.fcm.form_service.services.impls;

import com.project.fcm.form_service.clients.EventClient;
import com.project.fcm.form_service.dtos.requests.FormCreateRequest;
import com.project.fcm.form_service.dtos.responses.EventClientRespone;
import com.project.fcm.form_service.dtos.responses.FormResponse;
import com.project.fcm.form_service.models.Form;
import com.project.fcm.form_service.models.enums.FormStatus;
import com.project.fcm.form_service.models.enums.FormType;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FormServiceImpl implements FormService {

    private final FormRepository formRepository;
    private final FormQuestionService questionService;
    private final FormPermissionService permissionService;
    private final EventClient eventClient;

    @Override
    @Transactional
    public FormResponse createForm(FormCreateRequest request, UUID createdBy) {
        boolean isAdmin = SecurityUtil.isCurrentUserAdmin();

        if (request.getClubId() == null && !isAdmin) {
            throw new RuntimeException("Only admin can create default system forms");
        }

        if (request.getClubId() != null) {
            if (!permissionService.canCreateForm(createdBy, request.getClubId())) {
                throw new RuntimeException("User does not have permission to create this form");
            }
        }

        Form formEntity = FormMapper.fromRequest(request, createdBy);
        Form savedForm = formRepository.save(formEntity);

        if (request.getQuestions() != null && !request.getQuestions().isEmpty()) {
            savedForm.setQuestions(questionService.createQuestions(savedForm.getId(), request.getQuestions()));
        }

        return FormMapper.toResponse(savedForm);
    }

    @Override
    @Transactional
    public FormResponse approveReport(UUID formId) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new RuntimeException("Form not found"));

        if (!(form.getType() == FormType.EVENT_REPORT || form.getType() == FormType.CLUB_REPORT)) {
            throw new RuntimeException("Only EVENT_REPORT or CLUB_REPORT can be approved");
        }

        form.setStatus(FormStatus.APPROVED);
        return FormMapper.toResponse(formRepository.save(form));
    }

    @Override
    @Transactional
    public FormResponse rejectReport(UUID formId) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new RuntimeException("Form not found"));

        if (!(form.getType() == FormType.EVENT_REPORT || form.getType() == FormType.CLUB_REPORT)) {
            throw new RuntimeException("Only EVENT_REPORT or CLUB_REPORT can be rejected");
        }

        form.setStatus(FormStatus.REJECTED);
        return FormMapper.toResponse(formRepository.save(form));
    }

    @Override
    @Transactional
    public FormResponse updateForm(UUID formId, FormCreateRequest request) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new RuntimeException("Form not found"));

        permissionService.checkUpdatePermission(form);

        form.setTitle(request.getTitle());
        form.setDescription(request.getDescription());

        if (request.getType() != null && !request.getType().isBlank()) {
            try {
                form.setType(FormType.valueOf(request.getType().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid form type: " + request.getType());
            }
        }

        if (request.getQuestions() != null) {
            form.setQuestions(questionService.updateQuestions(formId, request.getQuestions()));
        }

        return FormMapper.toResponse(formRepository.save(form));
    }

    @Override
    @Transactional
    public void deleteForm(UUID formId) {
        formRepository.deleteById(formId);
    }

    @Override
    public Page<FormResponse> getAll(
            String search,
            String status,
            String clubId,
            String type,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable) {

        String keywordFilter = (search == null || search.isBlank()) ? null : search.trim();

        FormStatus statusFilter = null;
        if (status != null && !status.isBlank()) {
            try {
                statusFilter = FormStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid form status: " + status);
            }
        }

        UUID clubIdFilter = null;
        boolean filterClubId = false;
        if (clubId != null && !clubId.isBlank()) {
            if ("default".equalsIgnoreCase(clubId)) {
                clubIdFilter = null;
                filterClubId = true;
            } else if (!"all".equalsIgnoreCase(clubId)) {
                clubIdFilter = UUID.fromString(clubId);
                filterClubId = true;
            }
        }

        String typeFilter = (type == null || type.isBlank()) ? null : type.toUpperCase();

        Page<Form> forms = formRepository.searchForms(
                keywordFilter,
                statusFilter,
                filterClubId,
                clubIdFilter,
                typeFilter,
                from,
                to,
                pageable);

        return forms.map(FormMapper::toResponse);
    }

    @Override
    public FormResponse getFormById(UUID formId) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new RuntimeException("Form not found"));
        return FormMapper.toResponse(form);
    }

    public FormResponse createEventFeedback(UUID eventId) {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not logged in"));

        EventClientRespone event = eventClient.getEventById(eventId);
        if (event.getEndAt().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Cannot create feedback form before event ends");
        }

        if (!permissionService.canCreateForm(currentUserId, event.getClubId())) {
            throw new RuntimeException("Only club president or vice can create feedback form");
        }

        FormCreateRequest request = new FormCreateRequest();
        request.setTitle("Event Feedback");
        request.setType(FormType.EVENT_FEEDBACK.name());
        request.setClubId(event.getClubId());
        request.setTargetId(eventId);

        return createForm(request, currentUserId);
    }

    public FormResponse createClubFeedback(UUID clubId) {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not logged in"));

        if (!permissionService.canCreateForm(currentUserId, clubId)) {
            throw new RuntimeException("Only club president or vice can create feedback form");
        }

        FormCreateRequest request = new FormCreateRequest();
        request.setTitle("Club Feedback");
        request.setType(FormType.CLUB_FEEDBACK.name());
        request.setClubId(clubId);

        return createForm(request, currentUserId);
    }

    public FormResponse createPostReport(UUID postId) {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not logged in"));

        FormCreateRequest request = new FormCreateRequest();
        request.setTitle("Report Post");
        request.setType(FormType.CLUB_REPORT.name());
        request.setTargetId(postId);

        return createForm(request, currentUserId);
    }

    public FormResponse getClubFeedbackTemplate() {
        return FormMapper.toResponse(formRepository.findFirstByTypeAndClubIdIsNull(FormType.CLUB_FEEDBACK)
                .orElseThrow(() -> new RuntimeException("Club feedback template not found")));
    }

    @Override
    public FormResponse getEventFeedbackTemplate() {
        return FormMapper.toResponse(formRepository.findFirstByTypeAndClubIdIsNull(FormType.EVENT_FEEDBACK)
                .orElseThrow(() -> new RuntimeException("Event feedback template not found")));
    }

    @Override
    public FormResponse getReportTemplate() {
        return FormMapper.toResponse(formRepository.findFirstByTypeAndClubIdIsNull(FormType.REPORT)
                .orElseThrow(() -> new RuntimeException("Report template not found")));
    }

    @Override
    public List<FormResponse> getClubReport() {

        List<Form> forms = formRepository
                .findByTypeAndClubIdIsNull(FormType.CLUB_REPORT);

        if (forms.isEmpty()) {
            throw new RuntimeException("Template not found");
        }

        return forms.stream()
                .map(FormMapper::toResponse)
                .toList();
    }


}
