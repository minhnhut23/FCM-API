package com.project.fcm.club_service.dtos.requests;

import java.util.List;
import lombok.Data;

@Data
public class UpdateMembersRequestDTO {
    private List<UpdateMembersItemRequest> members;
}
