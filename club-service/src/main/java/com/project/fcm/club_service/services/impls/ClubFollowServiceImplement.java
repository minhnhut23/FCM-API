package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.responses.ClubFollowResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.ClubFollow;
import com.project.fcm.club_service.repositories.ClubFollowRepository;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.services.ClubFollowService;
import com.project.fcm.club_service.utils.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClubFollowServiceImplement implements ClubFollowService {

        private final ClubFollowRepository clubFollowRepository;
        private final ClubRepository clubRepository;

        @Override
        @Transactional
        public ClubFollowResponse followClub(UUID clubId) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not login"));

                if (clubFollowRepository.existsByUserIdAndClubId(userId, clubId)) {
                        throw new RuntimeException("Already Followed");
                }

                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found"));

                ClubFollow follow = new ClubFollow();
                follow.setUserId(userId);
                follow.setClub(club);
                follow.setCreatedAt(LocalDateTime.now());
                ClubFollow saved = clubFollowRepository.save(follow);

                return ClubFollowResponse.builder()
                                .userId(saved.getUserId())
                                .clubId(saved.getClub().getId())
                                .followAt(saved.getCreatedAt())
                                .build();
        }

        @Override
        @Transactional
        public void unfollowClub(UUID clubId) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not login"));

                if (!clubFollowRepository.existsByUserIdAndClubId(userId, clubId)) {
                        throw new RuntimeException("Not Followed Yet");
                }

                clubFollowRepository.deleteByUserIdAndClubId(userId, clubId);
        }

        @Override
        public List<ClubFollowResponse> getMyFollowedClubs() {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not login"));

                return clubFollowRepository.findAllByUserId(userId).stream()
                                .map(f -> ClubFollowResponse.builder()
                                                .clubId(f.getClub().getId())
                                                .followAt(f.getCreatedAt())
                                                .build())
                                .collect(Collectors.toList());
        }

        @Override
        public List<ClubFollowResponse> getFollowersByClub(UUID clubId) {
                return clubFollowRepository.findAllByClubId(clubId).stream()
                                .map(f -> ClubFollowResponse.builder()
                                                .userId(f.getUserId())
                                                .followAt(f.getCreatedAt())
                                                .build())
                                .collect(Collectors.toList());
        }

        // @Override
        // public boolean isFollowed(UUID clubId) {
        // UUID userId = SecurityUtil.getCurrentUserId()
        // .orElseThrow(() -> new RuntimeException("User not login"));

        // return clubFollowRepository.existsByUserIdAndClubId(userId, clubId);
        // }
}
