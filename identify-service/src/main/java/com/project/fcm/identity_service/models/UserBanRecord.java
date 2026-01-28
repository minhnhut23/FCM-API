//package com.project.fcm.identity_service.models;
//
//import com.project.fcm.identity_service.models.bases.BaseAuditableEntity;
//import jakarta.persistence.*;
//import lombok.Data;
//import lombok.EqualsAndHashCode;
//import lombok.NoArgsConstructor;
//import lombok.ToString;
//
//import java.time.LocalDateTime;
//
//@EqualsAndHashCode(callSuper = true)
//@ToString(callSuper = true)
//@Data
//@NoArgsConstructor
//@Entity
//@Table(name = "ban_record")
//public class UserBanRecord extends BaseAuditableEntity {
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id")
//    private User user;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "banned_by")
//    private User bannedBy;
//
//    private LocalDateTime bannedUntil;
//
//    private String reason;
//
//    private Boolean isActive;
//}
