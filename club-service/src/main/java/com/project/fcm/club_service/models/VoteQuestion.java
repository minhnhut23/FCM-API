//package com.project.fcm.club_service.models;
//
//import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
//import jakarta.persistence.*;
//import lombok.Data;
//import lombok.EqualsAndHashCode;
//import lombok.NoArgsConstructor;
//import lombok.ToString;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@EqualsAndHashCode(callSuper = true)
//@ToString(callSuper = true)
//@Data
//@NoArgsConstructor
//@Entity
//@Table(name = "vote_questions")
//public class VoteQuestion extends BaseAuditableEntity {
//    private String name;
//
//    @Column(nullable = false, columnDefinition = "boolean default true")
//    private Boolean isActive;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "club_id")
//    private Club club;
//
//    @OneToMany(mappedBy = "question", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<VoteOption> options = new ArrayList<>();
//}
