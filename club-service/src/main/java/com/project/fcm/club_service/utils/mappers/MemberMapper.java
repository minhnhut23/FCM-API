package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.Member;

public class MemberMapper {

    public static MemberResponse toResponse(Member member) {
        return MemberResponse.builder()
                .id(member.getId())
                .userId(member.getUserId())
                .name(member.getName())
                .code(member.getCode())
                .clubRoleId(
                        member.getClubRole() != null
                                ? member.getClubRole().getId()
                                : null)
                .clubRole(
                        member.getClubRole() != null
                                ? member.getClubRole().getName()
                                : null)
                .status(member.getStatus().name())
                .joinedDate(member.getJoinedDate())
                .leftDate(member.getLeftDate())
                .build();
    }
}
