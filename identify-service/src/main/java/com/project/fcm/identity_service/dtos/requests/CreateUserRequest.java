package com.project.fcm.identity_service.dtos.requests;

import com.project.fcm.identity_service.models.enums.Gender;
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
    private String role;
    private String avatar;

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

}
