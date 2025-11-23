package com.project.fcm.identity_service.utils.mappers;

import com.project.fcm.identity_service.dtos.requests.UpdateUserRequest;
import com.project.fcm.identity_service.dtos.responses.UserResponse;
import com.project.fcm.identity_service.models.User;
import com.project.fcm.identity_service.utils.InputValidator;

public class UserMapper {
        public static UserResponse toUser(User user) {
                UserResponse res = new UserResponse();
                res.setId(user.getId());
                res.setName(user.getName());
                res.setCode(user.getCode());
                res.setEmail(user.getEmail());
                res.setMajor(user.getMajor());
                res.setGender(user.getGender());
                res.setBirthday(user.getBirthday());
                // res.setAddress(user.getAddress());
                res.setNickname(user.getNickname());
                res.setIntroduction(user.getIntroduction());
                // res.setNationality(user.getNationality());
                // res.setEthnicity(user.getEthnicity());
                // res.setReligion(user.getReligion());
                res.setAvatarURL(user.getAvatarURL());
                res.setRole(user.getRole().getName());
                return res;
        }

        public static void updateFromRequest(User user, UpdateUserRequest request) {
                if (request.getName() != null)
                        user.setName(request.getName());
                if (request.getMajor() != null)
                        user.setMajor(request.getMajor());
                if (request.getGender() != null)
                        user.setGender(request.getGender());
                if (request.getBirthday() != null) {
                        if(InputValidator.isValidBirthday(request.getBirthday(), 18)) {
                                throw new RuntimeException("Invalid Birthday");
                        }
                        user.setBirthday(request.getBirthday());
                }
                // if (request.getAddress() != null) user.setAddress(request.getAddress());
                if (request.getNickname() != null)
                        user.setNickname(request.getNickname());
                if (request.getIntroduction() != null)
                        user.setIntroduction(request.getIntroduction());
                // if (request.getNationality() != null)
                // user.setNationality(request.getNationality());
                // if (request.getEthnicity() != null)
                // user.setEthnicity(request.getEthnicity());
                // if (request.getReligion() != null) user.setReligion(request.getReligion());
        }
}
