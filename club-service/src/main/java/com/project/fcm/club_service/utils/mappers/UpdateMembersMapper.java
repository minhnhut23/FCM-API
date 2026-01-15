package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.responses.UpdateMembersItemResponse;
import com.project.fcm.club_service.dtos.responses.UpdateMembersResponse;
import com.project.fcm.club_service.models.Member;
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
                                .rejectReason(req.getRejectReason())
                                .createdAt(req.getCreatedAt())
                                .signatureUrl(req.getSignatureUrl())
                                .members(
                                                req.getItems()
                                                                .stream()
                                                                .map(UpdateMembersMapper::toItemResponse)
                                                                .toList())
                                .build();
        }

        private static UpdateMembersItemResponse toItemResponse(UpdateMemberItem item) {

                Member oldMember = item.getOldMember();
                Member newMember = item.getNewMember();

                return UpdateMembersItemResponse.builder()
                                // ROLE
                                .roleId(item.getRole().getId())
                                .roleName(item.getRole().getName())

                                // OLD USER (đang giữ role)
                                .oldUserId(oldMember != null ? oldMember.getUserId() : null)
                                .oldUserName(oldMember != null ? oldMember.getName() : null)

                                // NEW USER (sẽ giữ role)
                                .newUserId(newMember != null ? newMember.getUserId() : null)
                                .newUserName(newMember != null ? newMember.getName() : null)
                                .build();
        }

}
