package com.project.fcm.club_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;


@Data
@AllArgsConstructor
public class SampleVoteOptionRequest {
    private String name;
    private List<SampleVoteAnswerRequest> answers;
}
