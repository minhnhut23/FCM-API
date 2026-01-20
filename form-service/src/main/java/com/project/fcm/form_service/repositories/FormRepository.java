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

    @Query("""
                SELECT f FROM Form f
                WHERE f.clubId = :clubId
                  AND (:search IS NULL OR LOWER(f.title) LIKE LOWER(CONCAT('%', :search, '%')))
                  AND (:status IS NULL OR f.status = :status)
                  AND (:type IS NULL OR f.type = :type)
                ORDER BY f.createdAt DESC
            """)
    Page<Form> findByClub(
            @Param("clubId") UUID clubId,
            @Param("search") String search,
            @Param("status") String status,
            @Param("type") String type,
            Pageable pageable);

    boolean existsByTitle(String title);

    Optional<Form> findFirstByTypeAndStatusAndClubIdIsNull(
            FormType type,
            FormStatus status);

    List<Form> findAllByTypeAndStatusAndClubIdIsNull(
            FormType type,
            FormStatus status);

    boolean existsByTypeAndTargetIdAndClubIdAndStatus(
            FormType type,
            UUID targetId,
            UUID clubId,
            FormStatus status);

    List<Form> findByTypeAndTargetId(FormType type, UUID targetId);

    Optional<Form> findFirstByTypeAndTargetIdAndStatus(
            FormType type,
            UUID targetId,
            FormStatus status);

    boolean existsByTypeAndTargetIdAndStatus(
            FormType type,
            UUID targetId,
            FormStatus status);

    Optional<Form> findFirstByTypeAndClubIdAndStatus(
            FormType type,
            UUID clubId,
            FormStatus status);

}
