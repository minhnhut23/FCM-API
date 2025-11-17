package com.project.fcm.club_service.dtos.responses;

import com.project.fcm.club_service.models.enums.AuditAction;
import com.project.fcm.club_service.models.enums.TransactionType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@RequiredArgsConstructor
public class AuditLogResponse {

    private UUID id;

    private UUID transactionId;

    private AuditAction action;

    private BigDecimal oldAmount;

    private String oldContent;

    private TransactionType oldType;

    private BigDecimal newAmount;

    private String newContent;

    private TransactionType newType;

    private LocalDateTime updatedAt;

}
