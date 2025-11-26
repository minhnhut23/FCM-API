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

        // ------------------------------
        // CREATE QUESTIONS
        // ------------------------------
        @Override
        @Transactional
        public List<FormQuestion> createQuestions(UUID formId, List<FormQuestionRequest> requests) {

                Form form = formRepository.findById(formId)
                                .orElseThrow(() -> new RuntimeException("Form not found"));

                List<FormQuestion> questions = requests.stream()
                                .map(req -> FormQuestion.builder()
                                                .form(form)
                                                .question(req.getQuestion())
                                                .type(QuestionType.valueOf(req.getType().toUpperCase()))
                                                .options(req.getOptions())
                                                .orderIndex(req.getOrderIndex())
                                                .build())
                                .collect(Collectors.toList());

                questionRepository.saveAll(questions);

                form.setQuestions(new ArrayList<>(questions)); // <-- ĐÃ SỬA

                return questions;
        }

        // ------------------------------
        // UPDATE QUESTIONS
        // ------------------------------
        @Override
        @Transactional
        public List<FormQuestion> updateQuestions(UUID formId, List<FormQuestionRequest> requests) {

                Form form = formRepository.findById(formId)
                                .orElseThrow(() -> new RuntimeException("Form not found"));

                // Xóa toàn bộ câu hỏi cũ
                questionRepository.deleteAll(form.getQuestions());
                form.getQuestions().clear();

                // Tạo danh sách mới
                List<FormQuestion> newQuestions = requests.stream()
                                .map(req -> FormQuestion.builder()
                                                .form(form)
                                                .question(req.getQuestion())
                                                .type(QuestionType.valueOf(req.getType().toUpperCase()))
                                                .options(req.getOptions())
                                                .orderIndex(req.getOrderIndex())
                                                .build())
                                .collect(Collectors.toList());

                questionRepository.saveAll(newQuestions);

                form.setQuestions(new ArrayList<>(newQuestions)); // <-- ĐÃ SỬA

                return newQuestions;
        }

        // ------------------------------
        // DELETE QUESTION
        // ------------------------------
        @Override
        @Transactional
        public void deleteQuestion(UUID questionId) {
                FormQuestion question = questionRepository.findById(questionId)
                                .orElseThrow(() -> new RuntimeException("Question not found"));

                questionRepository.delete(question);
        }

        // ------------------------------
        // GET QUESTIONS BY FORM
        // ------------------------------
        @Override
        public List<FormQuestionResponse> getQuestionsByFormId(UUID formId) {

                Form form = formRepository.findById(formId)
                                .orElseThrow(() -> new RuntimeException("Form not found"));

                return form.getQuestions().stream()
                                .sorted(Comparator.comparing(FormQuestion::getOrderIndex))
                                .map(FormQuestionMapper::toResponse)
                                .collect(Collectors.toList());
        }

}
