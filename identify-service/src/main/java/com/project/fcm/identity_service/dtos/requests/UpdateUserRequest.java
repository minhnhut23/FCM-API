package com.project.fcm.identify_service.dtos.requests;

import com.project.fcm.identify_service.models.enums.Gender;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
public class UpdateUserRequest {
    private String name;
    private String major;
    private Gender gender;
    private LocalDate birthday;
//    private String address;
    private String nickname;
    private String introduction;
//    private String nationality;
//    private String ethnicity;
//    private String religion;
    private MultipartFile avatar;
}
