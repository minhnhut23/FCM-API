package com.project.fcm.notification_service.dtos.responses;

import com.project.fcm.notification_service.models.enums.Gender;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class UserResponse {

    private UUID id;

    private String name;

    private String code;

    private String email;

    private String major;

    private Gender gender;

    private LocalDate birthday;

//    private String address;

    private String nickname;

    private String introduction;

//    private String nationality;
//
//    private String ethnicity;
//
//    private String religion;

    private String avatarURL;

    private String role;

}
