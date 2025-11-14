package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import com.project.fcm.club_service.models.enums.AuditAction;
import com.project.fcm.club_service.models.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@EqualsAndHashCode(callSuper = true)
@Table(name = "fund_transaction_audit")
public class FundTransactionAudit extends BaseAuditableEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditAction action;

    private BigDecimal oldAmount;
    private String oldContent;

    @Enumerated(EnumType.STRING)
    private TransactionType oldType;

    private BigDecimal newAmount;
    private String newContent;

    @Enumerated(EnumType.STRING)
    private TransactionType newType;

    @ManyToOne
    @JoinColumn(name = "transaction_id", nullable = false)
    private FundTransaction transaction;
}
