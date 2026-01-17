package com.project.fcm.form_service.repositories;

import com.project.fcm.form_service.models.Form;
import com.project.fcm.form_service.models.enums.FormStatus;
import com.project.fcm.form_service.models.enums.FormType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Repository
public interface FormRepository extends JpaRepository<Form, UUID> {

  @Query("""
          SELECT f FROM Form f
          WHERE (:status IS NULL OR f.status = :status)
            AND (:clubId IS NULL OR f.clubId = :clubId)
            AND (:type IS NULL OR f.type = :type)
            AND (
                 :keyword IS NULL
                 OR f.title ILIKE :keyword
                 OR f.description ILIKE :keyword
            )
      """)
  Page<Form> searchForms(
      @Param("keyword") String keyword,
      @Param("status") FormStatus status,
      @Param("clubId") UUID clubId,
      @Param("type") FormType type,
      Pageable pageable);

  boolean existsByTitle(String title);

  Optional<Form> findFirstByTypeAndClubIdIsNull(FormType type);

  List<Form> findByTypeAndClubIdIsNull(FormType type);
}
