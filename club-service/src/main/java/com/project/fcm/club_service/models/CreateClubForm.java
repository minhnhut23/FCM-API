package com.project.fcm.club_service.models;

import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.models.bases.BaseAuditableEntity;
import com.project.fcm.club_service.models.enums.CreateClubStatus;
import jakarta.persistence.*;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "create_club_requests")
public class CreateClubForm extends BaseAuditableEntity {

    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String introduction;

    @Column(columnDefinition = "TEXT")
    private String infoFileUrl;

    @Column(columnDefinition = "TEXT")
    private String avatarUrl;

    @Column(columnDefinition = "TEXT")
    private String backgroundUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CreateClubStatus status;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "founder_id", nullable = false, unique = true)
    private User founder;

    // ------------------------------------------------------------------
    public static CreateClubResponse toResponse(CreateClubForm proposal) {
        return CreateClubResponse.builder()
                .id(proposal.getId())
                .name(proposal.getName())
                .introduction(proposal.getIntroduction())
                .infoFileUrl(proposal.getInfoFileUrl())
                .avatarUrl(proposal.getAvatarUrl())
                .backgroundUrl(proposal.getBackgroundUrl())
                .status(proposal.getStatus())
                .founderId(proposal.getFounder() != null ? proposal.getFounder().getId() : null)
                .build();
    }

    public static CreateClubForm fromRequest(CreateClubRequest request, User founder) {
        return CreateClubForm.builder()
                .name(request.getName())
                .introduction(request.getIntroduction())
                .infoFileUrl(request.getInfoFileUrl())
                .avatarUrl(request.getAvatarUrl())
                .backgroundUrl(request.getBackgroundUrl())
                .status(CreateClubStatus.PENDING) // mặc định khi tạo mới
                .founder(founder)
                .build();
    }
}
