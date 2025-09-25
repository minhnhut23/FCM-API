package com.project.fcm.identify_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CreateListUserRequest {
    private List<CreateUserRequest> users;
}
