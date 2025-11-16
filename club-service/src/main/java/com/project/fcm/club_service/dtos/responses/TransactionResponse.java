package com.project.fcm.club_service.dtos.responses;

import com.project.fcm.club_service.models.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class TransactionResponse {
    private String content;
    private String money;
    private TransactionType type;
    private LocalDateTime createdAt;
}
