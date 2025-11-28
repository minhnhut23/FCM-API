package com.project.fcm.form_service.models.enums;

public enum FormStatus {
    DRAFT, // Chưa gửi, còn soạn thảo
    PENDING, // Chờ xử lý (đơn từ, report cần approval)
    APPROVED, // Được chấp nhận (đơn từ, report được duyệt)
    REJECTED, // Bị từ chối
    PUBLISHED // Form đã công khai (feedback, thông báo, event report)
}
