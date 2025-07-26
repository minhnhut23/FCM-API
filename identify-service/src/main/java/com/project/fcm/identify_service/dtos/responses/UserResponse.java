package com.project.fcm.identify_service.dtos.responses;

import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.models.enums.Gender;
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

    private String address;

    private String nickname;

    private String introduction;

    private String nationality;

    private String ethnicity;

    private String religion;

    private String avatarURL;

    private String role;

    public static UserResponse fromUser(User user) {
        UserResponse res = new UserResponse();
        res.setId(user.getId());
        res.setName(user.getName());
        res.setCode(user.getCode());
        res.setEmail(user.getEmail());
        res.setMajor(user.getMajor());
        res.setGender(user.getGender());
        res.setBirthday(user.getBirthday());
        res.setAddress(user.getAddress());
        res.setNickname(user.getNickname());
        res.setIntroduction(user.getIntroduction());
        res.setNationality(user.getNationality());
        res.setEthnicity(user.getEthnicity());
        res.setReligion(user.getReligion());
        res.setAvatarURL(user.getAvatarURL());
        res.setRole(user.getRole().getName());
        return res;
    }
}
