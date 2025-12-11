package com.project.fcm.club_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CreateClubSampleRequest {
    private String name;
    private String introduction;
    private String avatarUrl;
    private String backgroundUrl;
    private List<CreateMemberSampleRequest> members;
    private List<CreateTransactionRequest> transactions;
    private List<CreateSampleVoteRequest> votes;

    public CreateClubSampleRequest(String name, String introduction, String avatarUrl, String backgroundUrl, List<CreateMemberSampleRequest> members, List<CreateTransactionRequest> transactions) {
        this.name = name;
        this.introduction = introduction;
        this.avatarUrl = avatarUrl;
        this.backgroundUrl = backgroundUrl;
        this.members = members;
        this.transactions = transactions;
    }



}
