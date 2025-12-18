package com.project.fcm.form_service.services.impls;

import com.project.fcm.form_service.dtos.requests.FormAnswerRecordRequest;
import com.project.fcm.form_service.dtos.responses.FormAnswerRecordResponse;
import com.project.fcm.form_service.dtos.responses.FormAnswerResponse;
import com.project.fcm.form_service.models.Form;
import com.project.fcm.form_service.models.FormAnswer;
import com.project.fcm.form_service.models.FormAnswerRecord;
import com.project.fcm.form_service.models.FormQuestion;
import com.project.fcm.form_service.repositories.*;
import com.project.fcm.form_service.services.FormAnswerService;
import com.project.fcm.form_service.utils.SecurityUtil;
import com.project.fcm.form_service.utils.mappers.FormAnswerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FormAnswerServiceImpl implements FormAnswerService {

        private final FormRepository formRepository;
        private final FormQuestionRepository questionRepository;
        private final FormAnswerRecordRepository recordRepository;
        private final FormAnswerRepository answerRepository;

        @Override
        @Transactional
        public FormAnswerRecordResponse submitAnswer(FormAnswerRecordRequest request) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not authenticated"));

                Form form = formRepository.findById(request.getFormId())
                                .orElseThrow(() -> new RuntimeException("Form not found"));

                for (FormQuestion q : form.getQuestions()) {
                        if (q.isRequired()) {
                                boolean answered = request.getAnswers().stream()
                                                .anyMatch(a -> a.getQuestionId().equals(q.getId()));
                                if (!answered) {
                                        throw new IllegalArgumentException(
                                                        "Required question not answered: " + q.getQuestion());
                                }
                        }
                }

                FormAnswerRecord record = FormAnswerRecord.builder()
                                .form(form)
                                .userId(userId)
                                .build();

                Set<FormAnswer> items = request.getAnswers().stream()
                                .map(a -> {
                                        FormQuestion question = questionRepository.findById(a.getQuestionId())
                                                        .orElseThrow(() -> new RuntimeException(
                                                                        "Question not found: " + a.getQuestionId()));
                                        return FormAnswer.builder()
                                                        .record(record)
                                                        .question(question)
                                                        .value(a.getValue())
                                                        .build();
                                })
                                .collect(Collectors.toSet());

                record.setAnswers(items);
                recordRepository.save(record);

                return FormAnswerMapper.toResponse(record);
        }

        @Override
        public List<FormAnswerRecordResponse> getAnswersByFormId(UUID formId) {
                return recordRepository.findAllByFormId(formId).stream()
                                .map(FormAnswerMapper::toResponse)
                                .collect(Collectors.toList());
        }

        @Override
        public List<FormAnswerRecordResponse> getAnswersByUserId(UUID userId) {
                return recordRepository.findAllByUserId(userId).stream()
                                .map(FormAnswerMapper::toResponse)
                                .collect(Collectors.toList());
        }

        @Override
        public FormAnswerRecordResponse getAnswerByFormIdAndUserId(UUID formId, UUID userId) {
                return recordRepository.findAllByFormIdAndUserId(formId, userId).stream()
                                .findFirst()
                                .map(FormAnswerMapper::toResponse)
                                .orElse(null);
        }

        @Override
        @Transactional
        public void deleteAnswer(UUID recordId) {
                recordRepository.deleteById(recordId);
        }

        @Override
        public List<FormAnswerResponse> getAnswersByQuestionId(UUID questionId) {
                return answerRepository.findAllByQuestionId(questionId).stream()
                                .map(FormAnswerMapper::toItemResponse)
                                .collect(Collectors.toList());
        }

        @Override
        @Transactional
        public FormAnswerRecordResponse updateAnswer(UUID formId, FormAnswerRecordRequest request) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not authenticated"));

                FormAnswerRecord record = recordRepository.findAllByFormIdAndUserId(formId, userId).stream()
                                .findFirst()
                                .orElseThrow(() -> new RuntimeException("Answer not found"));

                Form form = record.getForm();

                // Validate câu hỏi bắt buộc
                for (FormQuestion q : form.getQuestions()) {
                        if (q.isRequired()) {
                                boolean answered = request.getAnswers().stream()
                                                .anyMatch(a -> a.getQuestionId().equals(q.getId()));
                                if (!answered) {
                                        throw new IllegalArgumentException(
                                                        "Required question not answered: " + q.getQuestion());
                                }
                        }
                }

                // Xóa câu trả lời cũ
                record.getAnswers().clear();
                answerRepository.deleteAllByRecordId(record.getId());

                // Map câu trả lời mới
                Set<FormAnswer> items = request.getAnswers().stream()
                                .map(a -> {
                                        FormQuestion question = questionRepository.findById(a.getQuestionId())
                                                        .orElseThrow(() -> new RuntimeException(
                                                                        "Question not found: " + a.getQuestionId()));
                                        return FormAnswer.builder()
                                                        .record(record)
                                                        .question(question)
                                                        .value(a.getValue())
                                                        .build();
                                })
                                .collect(Collectors.toSet());

                record.setAnswers(items);
                recordRepository.save(record);

                return FormAnswerMapper.toResponse(record);
        }
}
