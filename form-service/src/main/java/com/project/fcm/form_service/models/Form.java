package com.project.fcm.form_service.models;

import com.project.fcm.form_service.models.bases.BaseAuditableEntity;
import com.project.fcm.form_service.models.enums.FormStatus;
import com.project.fcm.form_service.models.enums.FormType;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;
import java.util.ArrayList;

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

    @Column(name = "created_by")
    private UUID createdBy;

    @Enumerated(EnumType.STRING)
    private FormType type;

    @Enumerated(EnumType.STRING)
    private FormStatus status;

    private UUID clubId;

    // Target cụ thể: eventId, postId, commentId, ...
    private UUID targetId;

    @Builder.Default
    @OneToMany(mappedBy = "form", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FormQuestion> questions = new ArrayList<>();

    public void addQuestion(FormQuestion question) {
        questions.add(question);
        question.setForm(this);
    }
}
