package com.project.fcm.club_service.models;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "update_members_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMemberItem {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "request_id")
    private UpdateMembersRecord request;

    private UUID memberId;

    private UUID roleId;
}
