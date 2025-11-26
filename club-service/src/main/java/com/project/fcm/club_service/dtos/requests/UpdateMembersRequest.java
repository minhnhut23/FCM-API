package com.project.fcm.club_service.dtos.requests;

import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class UpdateMembersRequest {
    private List<MemberUpdateItemRequest> members; // danh sách member + role muốn update
}
