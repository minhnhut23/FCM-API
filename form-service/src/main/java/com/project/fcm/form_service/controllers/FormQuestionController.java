package com.project.fcm.form_service.controllers;

import com.project.fcm.form_service.dtos.responses.FormQuestionResponse;
import com.project.fcm.form_service.services.FormQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/forms/{formId}/questions")
@RequiredArgsConstructor
public class FormQuestionController {

    private final FormQuestionService questionService;

    // Lấy tất cả câu hỏi của form
    @GetMapping
    public List<FormQuestionResponse> getQuestions(@PathVariable UUID formId) {
        return questionService.getQuestionsByFormId(formId);
    }

    // Xóa 1 câu hỏi
    @DeleteMapping("/{questionId}")
    public void deleteQuestion(@PathVariable UUID formId,
            @PathVariable UUID questionId) {
        questionService.deleteQuestion(questionId);
    }
}
