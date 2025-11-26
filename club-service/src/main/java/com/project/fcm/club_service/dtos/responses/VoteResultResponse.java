package com.project.fcm.club_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoteResultResponse {
    private UUID id;
    private String name;
    private int sum;
    private Boolean selected;
}
