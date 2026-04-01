//package com.project.fcm.club_service.models;
//
//import com.project.fcm.club_service.models.bases.BaseEntity;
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
//@Table(name = "vote_options")
//public class VoteOption extends BaseEntity {
//    private String name;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "question_id")
//    private VoteQuestion question;
//
//    @OneToMany(mappedBy = "option", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<Vote> vote = new ArrayList<>();
//}
