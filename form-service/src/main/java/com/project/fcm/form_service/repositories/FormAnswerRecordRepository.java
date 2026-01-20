package com.project.fcm.form_service.repositories;

import com.project.fcm.form_service.models.Form;
import com.project.fcm.form_service.models.FormAnswerRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FormAnswerRecordRepository extends JpaRepository<FormAnswerRecord, UUID> {

    List<FormAnswerRecord> findAllByFormId(UUID formId);

    List<FormAnswerRecord> findAllByUserId(UUID userId);

    List<FormAnswerRecord> findAllByFormIdAndUserId(UUID formId, UUID userId);

    List<FormAnswerRecord> findByFormIn(List<Form> forms);

    boolean existsByFormInAndUserId(List<Form> forms, UUID userId);

    Optional<FormAnswerRecord> findFirstByFormInAndUserId(
            List<Form> forms,
            UUID userId);

}
