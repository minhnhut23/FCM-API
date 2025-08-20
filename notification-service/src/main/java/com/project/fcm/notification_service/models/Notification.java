package com.project.fcm.notification_service.models;

import com.project.fcm.notification_service.models.bases.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
@NoArgsConstructor
@Entity
@Table(name = "notifications")
public class Notification extends BaseAuditableEntity {

    private String title;

    @Column(columnDefinition = "TEXT")
    private String redirectURL;

}
