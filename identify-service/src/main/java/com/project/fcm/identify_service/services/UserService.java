package com.project.fcm.identify_service.services;

import com.project.fcm.identify_service.dtos.requests.CreateUserRequest;
import com.project.fcm.identify_service.dtos.requests.UpdateUserRequest;
import com.project.fcm.identify_service.dtos.responses.ImportResponse;
import com.project.fcm.identify_service.dtos.responses.ImportResponse;
import com.project.fcm.identify_service.dtos.responses.UserResponse;
import com.project.fcm.identify_service.models.User;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

public interface UserService {
    User findUserByEmail(String email);

    UserResponse findUserById(UUID userId);

    UserResponse updateCurrentUser(UUID userId, UpdateUserRequest request);

    Page<UserResponse> searchUsers(String keyword, int page, int size);

    Page<UserResponse> findAllUsers(int page, int size);

    UserResponse updateStudentUser(UUID userId, UpdateUserRequest request);

    UserResponse createNewStudent(CreateUserRequest request);

    ImportResponse createNewStudentList(List<CreateUserRequest> requests);

    ImportResponse createNewStudentList(List<CreateUserRequest> requests);

    ImportResponse importStudentsFromExcel(MultipartFile file);

    Workbook exportStudentTemplate() throws IOException;

    Workbook exportStudents();

    ImportResponse importStudentsFromExcel(MultipartFile file);

    Workbook exportStudentTemplate() throws IOException;

    Workbook exportStudents();

}
