package com.project.fcm.club_service.dtos.samples;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateMemberSampleRequest {
    private String email;
    private int priority;
}
