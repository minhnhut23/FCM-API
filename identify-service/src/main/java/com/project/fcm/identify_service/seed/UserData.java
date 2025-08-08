package com.project.fcm.identify_service.seed;

import com.project.fcm.identify_service.dtos.requests.CreateUserRequest;
import com.project.fcm.identify_service.models.enums.Gender;

import java.time.LocalDate;
import java.util.List;

public class UserData {
    public static List<CreateUserRequest> sampleUsers() {
        return List.of(
                new CreateUserRequest(
                        "Tran Minh Nhut",
                        "nhuttmce171607@fpt.edu.vn",
                        LocalDate.of(2002, 12, 2)),
                new CreateUserRequest(
                        "Tran Minh Nhut",
                        "minhnhut23.work@gmail.com",
                        "ADMIN001",
                        Gender.MALE,
                        LocalDate.of(2000, 1, 1),
                        "admin"
                )
        );
    }
}
