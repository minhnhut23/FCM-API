package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.MemberClubResponse;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.Member;

public class MemberMapper {

    public static MemberResponse toResponse(Member member) {
        if (member == null) {
            return null;
        }
        return MemberResponse.builder()
                .id(member.getId())
                .userId(member.getUserId()) // chỉ giữ userId
                .status(member.getStatus().name())
                .roleName(member.getClubRole().getName())
                .build();
    }

    public static MemberClubResponse toResponseMemberClub(Member member) {
        if (member == null) {
            return null;
        }
        return MemberClubResponse.builder()
                .id(member.getId())
                .userId(member.getUserId()) // chỉ giữ userId
                .clubId(member.getClub().getId())
                .status(member.getStatus().name())
                .roleName(member.getClubRole().getName())
                .build();
    }
}
