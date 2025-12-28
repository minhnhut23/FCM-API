package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.UpdateMembersResponse;
import com.project.fcm.club_service.dtos.responses.UpdateMembersItemResponse;
import com.project.fcm.club_service.models.UpdateMemberItem;
import com.project.fcm.club_service.models.UpdateMembersRequest;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateMembersMapper {

        public static UpdateMembersResponse toResponse(UpdateMembersRequest req) {
                return UpdateMembersResponse.builder()
                                .requestId(req.getId())
                                .clubId(req.getClub().getId())
                                .senderId(req.getSenderId())
                                .status(req.getStatus())
                                .createdAt(req.getCreatedAt())
                                .members(
                                                req.getItems().stream()
                                                                .map(UpdateMembersMapper::toItemResponse) // sửa ở đây
                                                                .toList())
                                .build();
        }

        private static UpdateMembersItemResponse toItemResponse(UpdateMemberItem item) {
                return UpdateMembersItemResponse.builder()
                                .userId(item.getMember().getUserId())
                                .userName(item.getMember().getName())
                                .oldRoleId(item.getMember().getClubRole().getId())
                                .oldRoleName(item.getMember().getClubRole().getName())
                                .newRoleId(item.getRole().getId())
                                .newRoleName(item.getRole().getName())
                                .build();
        }
}
