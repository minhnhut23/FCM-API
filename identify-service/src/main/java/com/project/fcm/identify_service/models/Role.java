package com.project.fcm.identify_service.models;

import com.project.fcm.identify_service.models.bases.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Data
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "roles")
public class Role extends BaseEntity {

    public Role(String name) {
        this.name = name;
    }

    @Column(name = "name", unique = true)
    private String name;
}
