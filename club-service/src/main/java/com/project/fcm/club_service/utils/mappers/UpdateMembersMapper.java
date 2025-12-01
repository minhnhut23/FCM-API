package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.requests.MemberUpdateItemRequest;
import com.project.fcm.club_service.dtos.requests.UpdateMembersRequest;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.Member;
import com.project.fcm.club_service.models.UpdateMemberItem;
import com.project.fcm.club_service.models.UpdateMembersRecord;
import com.project.fcm.club_service.repositories.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class UpdateMembersMapper {

        /**
         * Chuyển DTO từ frontend thành entity UpdateMembersRecord + items
         */
//        public static UpdateMembersRecord toRecord(Club club, UUID senderId, UpdateMembersRequest request) {
//                UpdateMembersRecord record = UpdateMembersRecord.builder()
//                                .club(club)
//                                .senderId(senderId)
//                                .status(null) // PENDING mặc định sẽ set trong service
//                                .build();
//
//                List<UpdateMemberItem> items = request.getMembers().stream()
//                        .map(m -> {
//
//                                return UpdateMemberItem.builder()
//                                        .member(m.getMember())   // set entity, không phải UUID
//                                        .role(m.getRoleId())
//                                        .request(record)
//                                        .build();
//                        })
//                        .collect(Collectors.toList());
//
//                record.setItems(items);
//                return record;
//        }

        /**
         * Chuyển entity UpdateMembersRecord thành danh sách MemberRoleResponse
         * để trả về frontend khi approve
         */
        public static List<MemberUpdateItemRequest> toResponseList(UpdateMembersRecord record) {
                return record.getItems().stream()
                                .map(i -> MemberUpdateItemRequest.builder()
                                                .memberId(i.getMember().getId())
                                                .roleId(i.getRole().getId())
                                                .build())
                                .collect(Collectors.toList());
        }

        /**
         * Chuyển list UpdateMemberItem thành list DTO nếu cần
         */
        public static List<MemberUpdateItemRequest> toDTOList(List<UpdateMemberItem> items) {
                return items.stream()
                                .map(i -> MemberUpdateItemRequest.builder()
                                                .memberId(i.getMember().getId())
                                                .roleId(i.getRole().getId())
                                                .build())
                                .collect(Collectors.toList());
        }

}
