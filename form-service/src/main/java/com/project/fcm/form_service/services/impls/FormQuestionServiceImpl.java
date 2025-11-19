package com.project.fcm.form_service.services.impls;

import com.project.fcm.form_service.dtos.requests.FormQuestionRequest;
import com.project.fcm.form_service.dtos.responses.FormQuestionResponse;
import com.project.fcm.form_service.models.Form;
import com.project.fcm.form_service.models.FormQuestion;
import com.project.fcm.form_service.models.enums.QuestionType;
import com.project.fcm.form_service.repositories.FormQuestionRepository;
import com.project.fcm.form_service.repositories.FormRepository;
import com.project.fcm.form_service.services.FormQuestionService;
import com.project.fcm.form_service.utils.mappers.FormQuestionMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FormQuestionServiceImpl implements FormQuestionService {

    private final FormRepository formRepository;
    private final FormQuestionRepository questionRepository;

    @Override
    @Transactional
    public Set<FormQuestion> createQuestions(UUID formId, List<FormQuestionRequest> requests) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new RuntimeException("Form not found"));

        Set<FormQuestion> questions = requests.stream()
                .map(q -> FormQuestion.builder()
                        .form(form)
                        .question(q.getQuestion())
                        .type(QuestionType.valueOf(q.getType().toUpperCase()))
                        .options(q.getOptions())
                        .orderIndex(q.getOrderIndex())
                        .build())
                .collect(Collectors.toSet());

        questionRepository.saveAll(questions);
        return questions;
    }

    @Override
    @Transactional
    public Set<FormQuestion> updateQuestions(UUID formId, List<FormQuestionRequest> requests) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new RuntimeException("Form not found"));

        // Xóa tất cả câu hỏi cũ (các answer sẽ cascade delete)
        questionRepository.deleteAll(form.getQuestions());

        // Tạo lại các câu hỏi mới từ request
        Set<FormQuestion> updatedQuestions = requests.stream()
                .map(q -> FormQuestion.builder()
                        .form(form)
                        .question(q.getQuestion())
                        .type(QuestionType.valueOf(q.getType().toUpperCase()))
                        .options(q.getOptions())
                        .orderIndex(q.getOrderIndex())
                        .build())
                .collect(Collectors.toSet());

        questionRepository.saveAll(updatedQuestions);
        form.setQuestions(updatedQuestions);
        return updatedQuestions;
    }

    @Override
    @Transactional
    public void deleteQuestion(UUID questionId) {
        FormQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));
        questionRepository.delete(question);
    }

    @Override
    public List<FormQuestionResponse> getQuestionsByFormId(UUID formId) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new RuntimeException("Form not found"));

        if (form.getQuestions() == null || form.getQuestions().isEmpty()) {
            return List.of();
        }

        return form.getQuestions().stream()
                .sorted(Comparator.comparing(FormQuestion::getOrderIndex)) // optional sort
                .map(FormQuestionMapper::toResponse)
                .collect(Collectors.toList());
    }

}
