package com.project.fcm.club_service.models;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;
import java.util.UUID;

import com.project.fcm.club_service.models.enums.RequestStatus;

@Entity
@Table(name = "update_members_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMembersRecord {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "club_id")
    private Club club;

    private UUID senderId; // president gửi

    @Enumerated(EnumType.STRING)
    private RequestStatus status; // PENDING, APPROVED, REJECTED

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UpdateMemberItem> items;
}
