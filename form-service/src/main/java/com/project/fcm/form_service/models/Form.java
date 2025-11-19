package com.project.fcm.form_service.models;

import com.project.fcm.form_service.models.bases.BaseAuditableEntity;
import com.project.fcm.form_service.models.enums.FormStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = { "questions" })
@ToString(callSuper = true, exclude = { "questions" })
@Entity
@Table(name = "forms")
public class Form extends BaseAuditableEntity {

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Enumerated(EnumType.STRING)
    private FormStatus status;

    private UUID clubId;

    @Builder.Default
    @OneToMany(mappedBy = "form", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<FormQuestion> questions = new HashSet<>();

    public void addQuestion(FormQuestion question) {
        questions.add(question);
        question.setForm(this);
    }
}
