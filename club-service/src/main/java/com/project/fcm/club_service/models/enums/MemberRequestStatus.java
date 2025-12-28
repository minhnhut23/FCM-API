package com.project.fcm.club_service.models.enums;

public enum MemberRequestStatus {
    PENDING, // Chờ duyệt (JOIN/LEAVE user tạo)
    APPROVED, // Đã duyệt / Kick auto duyệt
    REJECTED, // Bị từ chối
    CANCELLED // User hủy
}