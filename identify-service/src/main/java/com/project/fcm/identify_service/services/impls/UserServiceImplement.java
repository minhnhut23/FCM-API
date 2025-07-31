package com.project.fcm.identify_service.services.impls;

import com.project.fcm.identify_service.dtos.requests.CreateUserRequest;
import com.project.fcm.identify_service.dtos.requests.UpdateUserRequest;
import com.project.fcm.identify_service.dtos.responses.UserResponse;
import com.project.fcm.identify_service.models.Role;
import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.models.enums.Gender;
import com.project.fcm.identify_service.repositories.RoleRepository;
import com.project.fcm.identify_service.repositories.UserRepository;
import com.project.fcm.identify_service.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class UserServiceImplement implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not Found!"));
    }

    @Override
    public User findUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not Found!"));
    }

    @Override
    public UserResponse updateCurrentUser(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getName() != null) user.setName(request.getName());
        if (request.getMajor() != null) user.setMajor(request.getMajor());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getBirthday() != null) user.setBirthday(request.getBirthday());
        if (request.getAddress() != null) user.setAddress(request.getAddress());
        if (request.getNickname() != null) user.setNickname(request.getNickname());
        if (request.getIntroduction() != null) user.setIntroduction(request.getIntroduction());
        if (request.getNationality() != null) user.setNationality(request.getNationality());
        if (request.getEthnicity() != null) user.setEthnicity(request.getEthnicity());
        if (request.getReligion() != null) user.setReligion(request.getReligion());
        if (request.getAvatarURL() != null) user.setAvatarURL(request.getAvatarURL());

        userRepository.save(user);

        return UserResponse.fromUser(user);
    }

    @Override
    public Page<UserResponse> searchUsers(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<User> users = userRepository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword, keyword, keyword, pageable);

        List<UserResponse> responseList = users.getContent()
                .stream()
                .filter(Objects::nonNull)
                .map(UserResponse::fromUser)
                .toList();
        return new PageImpl<>(responseList, pageable, users.getTotalElements());


    }

    @Override
    public Page<UserResponse> findAllUsers(int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<User> users = userRepository.findAll(pageable);

        List<UserResponse> responseList = users.getContent()
                .stream()
                .filter(Objects::nonNull)
                .map(UserResponse::fromUser)
                .toList();
        return new PageImpl<>(responseList, pageable, users.getTotalElements());
    }

    @Override
    public void addUser(CreateUserRequest request) {
        try {
            if (userRepository.findByEmail(request.getEmail()).isEmpty()) {
                User user = new User();
                user.setId(UUID.fromString(request.getId()));
                user.setName(request.getName());
                user.setEmail(request.getEmail());
                user.setCode(request.getCode());
                user.setMajor(request.getMajor());
                user.setGender(request.getGender());
                user.setBirthday(request.getBirthday());

                if (request.getRole().isEmpty()) {
                    Role role = roleRepository.findByName("student")
                            .orElseThrow(() -> new RuntimeException("Role not found: " + request.getRole()));
                    user.setRole(role);
                } else {
                    Role role = roleRepository.findByName(request.getRole())
                            .orElseThrow(() -> new RuntimeException("Role not found: " + request.getRole()));
                    user.setRole(role);
                }
                userRepository.save(user);
            }
            else {
                throw new RuntimeException("User already existed!");
            }
        } catch (RuntimeException ex) {
            throw new RuntimeException(ex.getMessage());
        }

    }

    @Override
    public UserResponse updateStudentUser(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!Objects.equals(user.getRole().getName(), "student")) throw new RuntimeException("You cannot edit this user");

        if (request.getName() != null) user.setName(request.getName());
        if (request.getMajor() != null) user.setMajor(request.getMajor());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getBirthday() != null) user.setBirthday(request.getBirthday());
        if (request.getAddress() != null) user.setAddress(request.getAddress());
        if (request.getNickname() != null) user.setNickname(request.getNickname());
        if (request.getIntroduction() != null) user.setIntroduction(request.getIntroduction());
        if (request.getNationality() != null) user.setNationality(request.getNationality());
        if (request.getEthnicity() != null) user.setEthnicity(request.getEthnicity());
        if (request.getReligion() != null) user.setReligion(request.getReligion());
        if (request.getAvatarURL() != null) user.setAvatarURL(request.getAvatarURL());

        userRepository.save(user);

        return UserResponse.fromUser(user);
    }
}
