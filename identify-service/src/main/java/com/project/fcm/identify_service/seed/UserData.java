package com.project.fcm.identify_service.seed;

import com.project.fcm.identify_service.dtos.requests.CreateUserRequest;

import java.time.LocalDate;
import java.util.List;

public class UserData {
    public static List<CreateUserRequest> sampleUsers() {
        return List.of(
                new CreateUserRequest(
                        "fcf709c5-6456-4c9b-a8dc-7fa2653c8331",
                        "Tran Minh Nhut",
                        "nhuttmce171607@fpt.edu.vn",
                        LocalDate.of(2002, 12, 2))
        );
    }
}
