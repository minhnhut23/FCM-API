package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
@NoArgsConstructor
@Entity
@Table(name = "treasurer_bank_info")
public class TreasurerBankInfo extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "treasurer_member_id", nullable = false, unique = true)
    private Member treasurer;

    private String bank;

    private String bankCode;

    private String accountName;

    private String accountNumber;

    private BigDecimal money;

}
