package com.project.fcm.identify_service.dtos.requests;

import com.project.fcm.identify_service.models.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {
    private String name;
    private String email;
    private String code;
    private String major;
    private Gender gender;
    private LocalDate birthday;
    private String nickname;
    private String introduction;
    private String avatarURL;
    private String role;

    public CreateUserRequest(String name, String email, LocalDate birthday) {
        this.name = name;
        this.email = email;
        this.birthday = birthday;
    }

    public CreateUserRequest(String name, String email, String code, Gender gender, LocalDate birthday, String role) {
        this.name = name;
        this.email = email;
        this.code = code;
        this.gender = gender;
        this.birthday = birthday;
        this.role = role;
    }

    public CreateUserRequest(String name, String email, String code, String major, Gender gender, LocalDate birthday, String role) {
        this.name = name;
        this.email = email;
        this.code = code;
        this.major = major;
        this.gender = gender;
        this.birthday = birthday;
        this.role = role;
    }
}
