package com.project.fcm.form_service.services;

import com.project.fcm.form_service.dtos.requests.FormQuestionRequest;
import com.project.fcm.form_service.dtos.responses.FormQuestionResponse;
import com.project.fcm.form_service.models.FormQuestion;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface FormQuestionService {

    Set<FormQuestion> createQuestions(UUID formId, List<FormQuestionRequest> requests);

    Set<FormQuestion> updateQuestions(UUID formId, List<FormQuestionRequest> requests);

    void deleteQuestion(UUID questionId);

    List<FormQuestionResponse> getQuestionsByFormId(UUID formId);
}
