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

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.List;


@Repository
public interface FormRepository extends JpaRepository<Form, UUID> {

  @Query("""
      SELECT f FROM Form f
      WHERE (:status IS NULL OR f.status = :status)
        AND (:filterClubId = false OR f.clubId = :clubId)
        AND (:type IS NULL OR UPPER(f.type) = :type)
        AND (:keyword IS NULL
             OR LOWER(f.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
             OR LOWER(f.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
        AND (:from IS NULL OR f.createdAt >= :from)
        AND (:to IS NULL OR f.createdAt <= :to)
      """)
  Page<Form> searchForms(
      @Param("keyword") String keyword,
      @Param("status") FormStatus status,
      @Param("filterClubId") boolean filterClubId,
      @Param("clubId") UUID clubId,
      @Param("type") String type,
      @Param("from") LocalDateTime from,
      @Param("to") LocalDateTime to,
      Pageable pageable);

  boolean existsByTitle(String title);

  Optional<Form> findFirstByTypeAndClubIdIsNull(FormType type);

  List<Form> findByTypeAndClubIdIsNull(FormType type);
}
