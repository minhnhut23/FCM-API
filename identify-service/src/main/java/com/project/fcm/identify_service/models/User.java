package com.project.fcm.identify_service.models;

import com.project.fcm.identify_service.models.bases.BaseAuditableEntity;
import com.project.fcm.identify_service.models.enums.Gender;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User extends BaseAuditableEntity {

    private String name;

    private String studentCode;

    private String email;

    private String major;

    private Gender gender;

    private LocalDate birthday;

    @Column(columnDefinition = "TEXT")
    private String address;

    private String nickname;

    @Column(columnDefinition = "TEXT")
    private String introduction;

    private String nationality;

    private String ethnicity;

    private String religion;

    @Column(columnDefinition = "TEXT")
    private String avatarURL;
}
