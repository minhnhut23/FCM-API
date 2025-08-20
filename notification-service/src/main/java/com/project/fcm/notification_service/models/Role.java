package com.project.fcm.notification_service.models;

import com.project.fcm.notification_service.models.bases.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true, exclude = "users")
@ToString(callSuper = true, exclude = "users")
@Data
@NoArgsConstructor
@Entity
@Table(name = "roles")
public class Role extends BaseEntity {

    public Role(String name) {
        this.name = name;
    }

    @Column(name = "name", unique = true)
    private String name;

    @OneToMany(mappedBy = "role", fetch = FetchType.LAZY)
    private List<User> users = new ArrayList<>();
}
