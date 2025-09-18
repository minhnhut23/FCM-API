package com.project.fcm.club_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
public class CreateClubSampleRequest {
    private String name;
    private String introduction;
    private List<CreateMemberSampleRequest> members;
}

