package com.project.fcm.identify_service.dtos.requests;

import com.project.fcm.identify_service.models.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class CreateUserRequest {
    private String id;
    private String name;
    private String email;
    private String code;
    private String major;
    private Gender gender;
    private LocalDate birthday;
    private String address;
    private String nickname;
    private String introduction;
    private String nationality;
    private String ethnicity;
    private String religion;
    private String avatarURL;
    private String role;

    public CreateUserRequest(String id, String name, String email, LocalDate birthday) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.birthday = birthday;
    }

}
