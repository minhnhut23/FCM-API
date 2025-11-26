package com.project.fcm.club_service.services;

import com.project.fcm.club_service.dtos.requests.MemberUpdateItemRequest;
import com.project.fcm.club_service.dtos.requests.UpdateMembersRequest;
import com.project.fcm.club_service.dtos.responses.MemberUpdateItemResponse;
import com.project.fcm.club_service.models.UpdateMembersRecord;
import com.project.fcm.club_service.models.enums.RequestStatus;

import java.util.List;
import java.util.UUID;

public interface UpdateMembersService {

    /**
     * President gửi request update member roles.
     * Trả về danh sách item đã gửi (memberId + roleId).
     * Kiểm tra:
     * - Phải có đủ role bắt buộc (president, treasurer, vice-president)
     * - Chỉ 1 người cho president và treasurer, vice-president có thể nhiều.
     */
    List<MemberUpdateItemRequest> sendUpdateMembersRequest(UUID clubId, UpdateMembersRequest request);

    /**
     * Admin approve request.
     * Trả về danh sách member đã cập nhật role.
     */
    List<MemberUpdateItemResponse> approveUpdateMembersRequest(UUID requestId);

    /**
     * Admin reject request.
     * Trả về thông báo success/failure.
     */
    String rejectUpdateMembersRequest(UUID requestId);

    /**
     * Lấy tất cả request của 1 club, có thể filter theo trạng thái.
     */
    List<UpdateMembersRecord> getRequestsByClub(UUID clubId, RequestStatus status);

    /**
     * Lấy tất cả request gửi bởi 1 user.
     */
    List<UpdateMembersRecord> getRequestsBySender(UUID senderId);
}
