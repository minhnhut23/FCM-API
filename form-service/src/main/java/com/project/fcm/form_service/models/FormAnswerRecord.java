package com.project.fcm.form_service.models;

import com.project.fcm.form_service.models.bases.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = { "answers" })
@ToString(callSuper = true, exclude = { "answers" })
@Entity
@Table(name = "form_answer_records")
public class FormAnswerRecord extends BaseAuditableEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_id")
    private Form form;

    private String status; // submitted / draft

    @Builder.Default
    @OneToMany(mappedBy = "record", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<FormAnswer> answers = new HashSet<>();

    public void addAnswer(FormAnswer answer) {
        answers.add(answer);
        answer.setRecord(this);
    }
}
