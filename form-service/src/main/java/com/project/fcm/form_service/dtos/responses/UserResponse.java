package com.project.fcm.form_service.dtos.responses;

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

    private String gender;

    private LocalDate birthday;

    // private String address;

    private String nickname;

    private String introduction;

    // private String nationality;
    //
    // private String ethnicity;
    //
    // private String religion;

    private String avatarURL;

    private String role;

}
