package com.project.fcm.club_service.models;

import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.UUID;

//@EqualsAndHashCode(callSuper = true)
//@ToString(callSuper = true)
//@Data
//@NoArgsConstructor
//@Entity
//@Table(name = "votes")
//public class Vote extends BaseAuditableEntity {
//    private UUID votedBy;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "option_id")
//    private VoteOption option;
//}
