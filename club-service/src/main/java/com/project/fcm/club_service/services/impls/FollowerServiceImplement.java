package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.responses.FollowerResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.Follower;
import com.project.fcm.club_service.repositories.FollowerRepository;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.services.FollowerService;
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
public class FollowerServiceImplement implements FollowerService {

        private final FollowerRepository followerRepository;
        private final ClubRepository clubRepository;

        @Override
        @Transactional
        public FollowerResponse followClub(UUID clubId) {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not login"));

                if (followerRepository.existsByUserIdAndClubId(userId, clubId)) {
                        throw new RuntimeException("Already Followed");
                }

                Club club = clubRepository.findById(clubId)
                                .orElseThrow(() -> new RuntimeException("Club not found"));

                Follower follow = new Follower();
                follow.setUserId(userId);
                follow.setClub(club);
                follow.setCreatedAt(LocalDateTime.now());
                Follower saved = followerRepository.save(follow);

                return FollowerResponse.builder()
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

                if (!followerRepository.existsByUserIdAndClubId(userId, clubId)) {
                        throw new RuntimeException("Not Followed Yet");
                }

                followerRepository.deleteByUserIdAndClubId(userId, clubId);
        }

        @Override
        public List<FollowerResponse> getMyFollowedClubs() {
                UUID userId = SecurityUtil.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not login"));

                return followerRepository.findAllByUserId(userId).stream()
                                .map(f -> FollowerResponse.builder()
                                                .clubId(f.getClub().getId())
                                                .followAt(f.getCreatedAt())
                                                .build())
                                .collect(Collectors.toList());
        }

        @Override
        public List<FollowerResponse> getFollowersByClub(UUID clubId) {
                return followerRepository.findAllByClubId(clubId).stream()
                                .map(f -> FollowerResponse.builder()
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
