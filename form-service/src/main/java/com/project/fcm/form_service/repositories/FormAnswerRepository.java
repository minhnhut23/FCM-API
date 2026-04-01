package com.project.fcm.form_service.repositories;

import com.project.fcm.form_service.models.FormAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FormAnswerRepository extends JpaRepository<FormAnswer, UUID> {

    List<FormAnswer> findAllByQuestionId(UUID questionId);

    List<FormAnswer> findAllByRecordId(UUID recordId);

    void deleteAllByRecordId(UUID recordId);
}
