package com.project.fcm.identity_service.models;

import com.project.fcm.identity_service.models.bases.BaseAuditableEntity;
import com.project.fcm.identity_service.models.enums.Gender;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User extends BaseAuditableEntity {

    private String name;

    private String code;

    private String email;

    private String major;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private LocalDate birthday;

//    @Column(columnDefinition = "TEXT")
//    private String address;

    private String nickname;

    @Column(columnDefinition = "TEXT")
    private String introduction;
//
//    private String nationality;
//
//    private String ethnicity;
//
//    private String religion;

    @Column(columnDefinition = "TEXT")
    private String avatarURL;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id")
    private Role role;

//    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
//    private List<UserBanRecord> banRecords = new ArrayList<>();
//
//    @OneToMany(mappedBy = "bannedBy", fetch = FetchType.LAZY)
//    private List<UserBanRecord> banActions = new ArrayList<>();

}
