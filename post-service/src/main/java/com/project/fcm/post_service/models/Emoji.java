package com.project.fcm.post_service.models;

import com.project.fcm.post_service.models.bases.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
@NoArgsConstructor
@Entity
@Table(name = "emojis")
public class Emoji extends BaseAuditableEntity {

    @Column(nullable = false, unique = true)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String icon;

    @OneToMany(mappedBy = "emoji")
    private List<PostInteraction> interactions = new ArrayList<>();

    public Emoji(String code, String icon) {
        this.code = code;
        this.icon = icon;
    }
}
