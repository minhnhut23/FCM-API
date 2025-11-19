package com.project.fcm.form_service.repositories;

import com.project.fcm.form_service.models.FormAnswerRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FormAnswerRecordRepository extends JpaRepository<FormAnswerRecord, UUID> {

    List<FormAnswerRecord> findAllByFormId(UUID formId);

    List<FormAnswerRecord> findAllByUserId(UUID userId);

    List<FormAnswerRecord> findAllByFormIdAndUserId(UUID formId, UUID userId);
}
