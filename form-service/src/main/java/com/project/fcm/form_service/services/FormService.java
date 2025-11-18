package com.project.fcm.form_service.services;

import com.project.fcm.form_service.dtos.requests.FormCreateRequest;
import com.project.fcm.form_service.dtos.responses.FormResponse;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FormService {

    FormResponse createForm(FormCreateRequest request, UUID createdBy);

    FormResponse getFormById(UUID formId);

    Page<FormResponse> getForms(UUID createdBy, String status, String keyword, Pageable pageable);

    FormResponse updateForm(UUID formId, FormCreateRequest request);

    void deleteForm(UUID formId);
}
