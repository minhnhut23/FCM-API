package com.project.fcm.notification_service.models;

import com.project.fcm.notification_service.models.bases.BaseAuditableEntity;
import jakarta.persistence.*;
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
@Table(name = "notifications")
public class Notification extends BaseAuditableEntity {

    private String title;

    @Column(columnDefinition = "TEXT")
    private String redirectURL;

    @OneToMany(mappedBy = "notification", fetch = FetchType.LAZY)
    private List<UserNotification> users = new ArrayList<>();
}
