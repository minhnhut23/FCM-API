package com.project.fcm.form_service.repositories;

import com.project.fcm.form_service.models.Form;
import com.project.fcm.form_service.models.enums.FormStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface FormRepository extends JpaRepository<Form, UUID> {
        @Query("""
                            SELECT f FROM Form f
                            WHERE (:createdBy IS NULL OR f.createdBy = :createdBy)
                              AND (:status IS NULL OR f.status = :status)
                              AND (:keyword IS NULL OR LOWER(f.title) LIKE %:keyword% OR LOWER(f.description) LIKE %:keyword%)
                        """)
        Page<Form> searchForms(
                        @Param("createdBy") UUID createdBy,
                        @Param("status") FormStatus status,
                        @Param("keyword") String keyword,
                        Pageable pageable);

        boolean existsByTitle(String title);
}
