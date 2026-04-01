package com.project.fcm.form_service.services.impls;

import com.project.fcm.form_service.clients.EventClient;
import com.project.fcm.form_service.dtos.requests.FormAnswerRecordRequest;
import com.project.fcm.form_service.dtos.requests.FormCreateRequest;
import com.project.fcm.form_service.dtos.responses.EventClientRespone;
import com.project.fcm.form_service.dtos.responses.FormResponse;
import com.project.fcm.form_service.models.Form;
import com.project.fcm.form_service.models.FormQuestion;
import com.project.fcm.form_service.models.enums.FormStatus;
import com.project.fcm.form_service.models.enums.FormType;
import com.project.fcm.form_service.repositories.FormRepository;
import com.project.fcm.form_service.services.FormAnswerService;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FormServiceImpl implements FormService {

        private final FormRepository formRepository;
        private final FormQuestionService questionService;
        private final FormQuestionService questionRepository;
        private final FormPermissionService permissionService;
        private final FormAnswerService formAnswerService;
        private final EventClient eventClient;

        // @Override
        // @Transactional
        // public FormResponse createForm(FormCreateRequest request, UUID createdBy) {
        // boolean isAdmin = SecurityUtil.isCurrentUserAdmin();

        // if (request.getClubId() == null && !isAdmin) {
        // throw new RuntimeException("Only admin can create default system forms");
        // }

        // if (request.getClubId() != null) {
        // if (!permissionService.canCreateForm(createdBy, request.getClubId())) {
        // throw new RuntimeException("User does not have permission to create this
        // form");
        // }
        // }

        // Form formEntity = FormMapper.fromRequest(request, createdBy);
        // Form savedForm = formRepository.save(formEntity);

        // if (request.getQuestions() != null && !request.getQuestions().isEmpty()) {
        // savedForm.setQuestions(questionService.createQuestions(savedForm.getId(),
        // request.getQuestions()));
        // }

        // return FormMapper.toResponse(savedForm);
        // }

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

        // @Override
        // @Transactional
        // public FormResponse updateForm(UUID formId, FormCreateRequest request) {
        // Form form = formRepository.findById(formId)
        // .orElseThrow(() -> new RuntimeException("Form not found"));

        // permissionService.checkUpdatePermission(form);

        // form.setTitle(request.getTitle());
        // form.setDescription(request.getDescription());

        // if (request.getType() != null && !request.getType().isBlank()) {
        // try {
        // form.setType(FormType.valueOf(request.getType().toUpperCase()));
        // } catch (IllegalArgumentException e) {
        // throw new RuntimeException("Invalid form type: " + request.getType());
        // }
        // }

        // if (request.getQuestions() != null) {
        // form.setQuestions(questionService.updateQuestions(formId,
        // request.getQuestions()));
        // }

        // return FormMapper.toResponse(formRepository.save(form));
        // }

        // @Override
        // @Transactional
        // public void deleteForm(UUID formId) {
        // formRepository.deleteById(formId);
        // }

        @Override
        public Page<FormResponse> getAll(
                        String search,
                        String status,
                        String clubId,
                        String type,
                        Pageable pageable) {

                String keyword = (search == null || search.isBlank())
                                ? null
                                : "%" + search.trim() + "%";

                FormStatus statusFilter = (status == null || status.isBlank())
                                ? null
                                : FormStatus.valueOf(status.trim().toUpperCase());

                UUID clubUuid = (clubId == null || clubId.isBlank())
                                ? null
                                : UUID.fromString(clubId);

                FormType typeFilter = (type == null || type.isBlank())
                                ? null
                                : FormType.valueOf(type.trim().toUpperCase());

                return formRepository.searchForms(
                                keyword,
                                statusFilter,
                                clubUuid,
                                typeFilter,
                                pageable).map(FormMapper::toResponse);
        }

        @Override
        public Page<FormResponse> getFormsByClub(
                        UUID clubId,
                        String search,
                        String status,
                        String type,
                        Pageable pageable) {

                FormStatus statusFilter = (status == null || status.isBlank())
                                ? null
                                : FormStatus.valueOf(status.toUpperCase());

                FormType typeFilter = (type == null || type.isBlank())
                                ? null
                                : FormType.valueOf(type.toUpperCase());

                return formRepository.findByClub(
                                clubId,
                                search,
                                statusFilter,
                                typeFilter,
                                pageable).map(FormMapper::toResponse);
        }

        @Override
        public FormResponse getFormById(UUID formId) {
                Form form = formRepository.findById(formId)
                                .orElseThrow(() -> new RuntimeException("Form not found"));
                return FormMapper.toResponse(form);
        }

        // public FormResponse createEventFeedback(UUID eventId) {
        // UUID currentUserId = SecurityUtil.getCurrentUserId()
        // .orElseThrow(() -> new RuntimeException("User not logged in"));

        // EventClientRespone event = eventClient.getEventById(eventId);
        // if (event.getEndAt().isAfter(LocalDateTime.now())) {
        // throw new RuntimeException("Cannot create feedback form before event ends");
        // }

        // if (!permissionService.canCreateForm(currentUserId, event.getClubId())) {
        // throw new RuntimeException("Only club president or vice can create feedback
        // form");
        // }

        // FormCreateRequest request = new FormCreateRequest();
        // request.setTitle("Event Feedback");
        // request.setType(FormType.EVENT_FEEDBACK.name());
        // request.setClubId(event.getClubId());
        // request.setTargetId(eventId);

        // return createForm(request, currentUserId);
        // }

        // public FormResponse createClubFeedback(UUID clubId) {
        // UUID currentUserId = SecurityUtil.getCurrentUserId()
        // .orElseThrow(() -> new RuntimeException("User not logged in"));

        // if (!permissionService.canCreateForm(currentUserId, clubId)) {
        // throw new RuntimeException("Only club president or vice can create feedback
        // form");
        // }

        // FormCreateRequest request = new FormCreateRequest();
        // request.setTitle("Club Feedback");
        // request.setType(FormType.CLUB_FEEDBACK.name());
        // request.setClubId(clubId);

        // return createForm(request, currentUserId);
        // }

        // public FormResponse createPostReport(UUID postId) {
        // UUID currentUserId = SecurityUtil.getCurrentUserId()
        // .orElseThrow(() -> new RuntimeException("User not logged in"));

        // FormCreateRequest request = new FormCreateRequest();
        // request.setTitle("Report Post");
        // request.setType(FormType.CLUB_REPORT.name());
        // request.setTargetId(postId);

        // return createForm(request, currentUserId);
        // }

        // @Override
        // public FormResponse getEventFeedbackTemplate() {
        // return formRepository
        // .findFirstByTypeAndStatusAndClubIdIsNull(
        // FormType.EVENT_FEEDBACK,
        // FormStatus.DRAFT)
        // .map(FormMapper::toResponse)
        // .orElseThrow(() -> new RuntimeException("Event feedback template not
        // found"));
        // }

        // @Override
        // public FormResponse getClubFeedbackTemplate() {
        // return formRepository
        // .findFirstByTypeAndStatusAndClubIdIsNull(
        // FormType.CLUB_FEEDBACK,
        // FormStatus.DRAFT)
        // .map(FormMapper::toResponse)
        // .orElseThrow(() -> new RuntimeException("Club feedback template not found"));
        // }

        @Override
        public FormResponse getReportTemplate() {
                return formRepository
                                .findFirstByTypeAndStatusAndClubIdIsNull(
                                                FormType.REPORT,
                                                FormStatus.DRAFT)
                                .map(FormMapper::toResponse)
                                .orElseThrow(() -> new RuntimeException("Report template not found"));
        }

        @Override
        public List<FormResponse> getClubReportTemplates() {
                return formRepository
                                .findAllByTypeAndStatusAndClubIdIsNull(
                                                FormType.CLUB_REPORT,
                                                FormStatus.DRAFT)
                                .stream()
                                .map(FormMapper::toResponse)
                                .toList();
        }

        @Override
        @Transactional
        public FormResponse submitFromTemplate(
                        UUID clubId,
                        UUID targetId,
                        FormAnswerRecordRequest answerRequest) {

                // ===== 0. Lấy user hiện tại =====
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not authenticated"));

                // ===== 1. Lấy form template =====
                Form template = formRepository.findById(answerRequest.getFormId())
                                .orElseThrow(() -> new RuntimeException("Template not found"));

                if (template.getClubId() != null) {
                        throw new RuntimeException("This form is not a template");
                }

                FormType type = template.getType();

                // ===== 2. Validate targetId =====
                if (type == FormType.REPORT && targetId == null) {
                        throw new RuntimeException("targetId is required for report form");
                }

                // ===== 3. Tạo form instance từ template =====
                Form instance = Form.builder()
                                .title(template.getTitle())
                                .description(template.getDescription())
                                .type(type)
                                .clubId(clubId)
                                .targetId(targetId)
                                .status(FormStatus.PENDING)
                                .createdBy(userId)
                                .build();

                formRepository.save(instance);

                // ===== 4. Clone questions + map oldId -> newId =====
                Map<UUID, UUID> questionIdMap = new HashMap<>();

                if (template.getQuestions() != null && !template.getQuestions().isEmpty()) {
                        List<FormQuestion> clonedQuestions = new ArrayList<>();

                        for (FormQuestion q : template.getQuestions()) {
                                FormQuestion cloned = FormQuestion.builder()
                                                .form(instance)
                                                .question(q.getQuestion())
                                                .type(q.getType())
                                                .required(q.isRequired())
                                                .options(q.getOptions())
                                                .build();

                                clonedQuestions.add(cloned);
                        }

                        instance.setQuestions(clonedQuestions);

                        // persist để sinh ID
                        formRepository.saveAndFlush(instance);

                        // map ID sau khi persist
                        for (int i = 0; i < template.getQuestions().size(); i++) {
                                questionIdMap.put(
                                                template.getQuestions().get(i).getId(),
                                                instance.getQuestions().get(i).getId());
                        }
                }

                // ===== 5. Update answerRequest (formId + questionId mới) =====
                answerRequest.setFormId(instance.getId());

                if (answerRequest.getAnswers() != null) {
                        answerRequest.getAnswers().forEach(a -> {
                                UUID newQuestionId = questionIdMap.get(a.getQuestionId());
                                if (newQuestionId == null) {
                                        throw new RuntimeException("Invalid questionId in answer request");
                                }
                                a.setQuestionId(newQuestionId);
                        });
                }

                // ===== 6. Submit answer cho form instance =====
                formAnswerService.submitAnswer(answerRequest);

                // ===== 7. Response =====
                return FormMapper.toResponse(instance);
        }

        @Override
        @Transactional
        public FormResponse createClubFeedbackForm(UUID clubId) {

                // 1. Lấy template
                Form template = formRepository
                                .findFirstByTypeAndStatusAndClubIdIsNull(
                                                FormType.CLUB_FEEDBACK,
                                                FormStatus.DRAFT)
                                .orElseThrow(() -> new RuntimeException("Club feedback template not found"));

                // 2. Clone form
                Form form = Form.builder()
                                .title(template.getTitle())
                                .description(template.getDescription())
                                .type(FormType.CLUB_FEEDBACK)
                                .status(FormStatus.ACTIVE)
                                .clubId(clubId)
                                .createdBy(template.getCreatedBy())
                                .build();

                formRepository.save(form);

                // 3. Clone questions
                List<FormQuestion> questions = template.getQuestions().stream()
                                .map(q -> FormQuestion.builder()
                                                .form(form)
                                                .question(q.getQuestion())
                                                .type(q.getType())
                                                .options(q.getOptions())
                                                .orderIndex(q.getOrderIndex())
                                                .required(q.isRequired())
                                                .build())
                                .toList();

                form.setQuestions(questions);
                formRepository.save(form);

                return FormMapper.toResponse(form);
        }

        // ================= EVENT FEEDBACK =================
        @Override
        @Transactional
        public void createEventFeedbackForm(UUID eventId) {

                // 1. Nếu đã tồn tại feedback form cho event → bỏ qua
                boolean existed = formRepository.existsByTypeAndTargetIdAndStatus(
                                FormType.EVENT_FEEDBACK,
                                eventId,
                                FormStatus.ACTIVE);

                if (existed) {
                        return;
                }

                // 2. Lấy template
                Form template = formRepository
                                .findFirstByTypeAndStatusAndClubIdIsNull(
                                                FormType.EVENT_FEEDBACK,
                                                FormStatus.DRAFT)
                                .orElseThrow(() -> new RuntimeException("Event feedback template not found"));

                // 3. Tạo form gắn với event
                Form form = Form.builder()
                                .title(template.getTitle())
                                .description(template.getDescription())
                                .type(FormType.EVENT_FEEDBACK)
                                .status(FormStatus.ACTIVE)
                                .targetId(eventId)
                                .createdBy(template.getCreatedBy())
                                .build();

                // 4. Clone questions
                template.getQuestions().forEach(q -> {
                        FormQuestion clone = FormQuestion.builder()
                                        .question(q.getQuestion())
                                        .type(q.getType())
                                        .options(q.getOptions())
                                        .orderIndex(q.getOrderIndex())
                                        .required(q.isRequired())
                                        .build();
                        form.addQuestion(clone);
                });

                // 5. Save
                formRepository.save(form);
        }

        @Override
        @Transactional(readOnly = true)
        public FormResponse getEventFeedbackFormByEventId(UUID eventId) {

                Form form = formRepository
                                .findFirstByTypeAndTargetIdAndStatus(
                                                FormType.EVENT_FEEDBACK,
                                                eventId,
                                                FormStatus.ACTIVE)
                                .orElseThrow(() -> new RuntimeException(
                                                "Event feedback form not found"));

                return FormMapper.toResponse(form);
        }

        @Override
        @Transactional(readOnly = true)
        public FormResponse getClubFeedbackFormByClubId(UUID clubId) {

                Form form = formRepository
                                .findFirstByTypeAndClubIdAndStatus(
                                                FormType.CLUB_FEEDBACK,
                                                clubId,
                                                FormStatus.ACTIVE)
                                .orElseThrow(() -> new RuntimeException(
                                                "Club feedback form not found"));

                return FormMapper.toResponse(form);
        }

}
