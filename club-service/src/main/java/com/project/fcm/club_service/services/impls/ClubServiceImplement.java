package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.UpdateClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.models.enums.MemberRequestStatus;
import com.project.fcm.club_service.models.enums.MemberRequestType;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.repositories.MemberRequestRepository;
import com.project.fcm.club_service.search.ClubSearchService;
import com.project.fcm.club_service.services.CloudinaryService;
import com.project.fcm.club_service.services.ClubService;
import com.project.fcm.club_service.services.FollowerService;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.ClubMapper;
import com.project.fcm.club_service.messaging.ConversationSender;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClubServiceImplement implements ClubService {

    private final ClubRepository clubRepository;
    private final CloudinaryService cloudinaryService;
    private final MemberService memberService;
    private final MemberRequestRepository memberRequestRepository;
    private final MemberRepository memberRepository;
    private final ClubSearchService clubSearchService;
    private final FollowerService followerService;
    private final ConversationSender conversationSender;

    @Override
    public Page<ClubResponse> getAllClubs(Pageable pageable, String keyword) {
        UUID currentUserId = SecurityUtil.getCurrentUserId().orElse(null);
        boolean isAdmin = SecurityUtil.isCurrentUserAdmin();

        Page<Club> page;

        boolean hasKeyword = keyword != null && !keyword.isBlank();
        List<ClubStatus> userVisibleStatuses = List.of(ClubStatus.ACTIVE);
        List<ClubStatus> adminVisibleStatuses = List.of(ClubStatus.ACTIVE, ClubStatus.TRIAL, ClubStatus.DELETED);

        if (isAdmin) {
            // ADMIN
            if (!hasKeyword) {
                page = clubRepository.findByStatusIn(adminVisibleStatuses, pageable);
            } else {
                page = clubRepository.getByKeywordForStatuses(
                        adminVisibleStatuses,
                        keyword,
                        pageable);
            }
        } else {
            // USER -> active ,
            if (!hasKeyword) {
                page = clubRepository.findByStatusIn(userVisibleStatuses, pageable);
            } else {
                page = clubRepository.getByKeywordForStatuses(
                        userVisibleStatuses,
                        keyword,
                        pageable);
            }
        }

        return page.map(club -> {
            ClubResponse res = ClubMapper.toResponse(club);
            applyStatusesMemberAndFollow(res, currentUserId, club.getId());
            return res;
        });
    }

    @Override
    public ClubResponse getClubById(UUID clubId) {
        UUID currentUserId = SecurityUtil.getCurrentUserId().orElse(null);
        boolean isAdmin = SecurityUtil.isCurrentUserAdmin();

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("Club with ID " + clubId + " not found"));

        if (!isAdmin && club.getStatus() == ClubStatus.DELETED) {
            throw new NoSuchElementException("Club with ID " + clubId + " not found");
        }

        ClubResponse res = ClubMapper.toResponse(club);
        applyStatusesMemberAndFollow(res, currentUserId, club.getId());
        return res;
    }

    @Override
    @Transactional
    public ClubResponse updateClub(UUID clubId, UpdateClubRequest updateInfo) {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("Please log in to continue."));

        boolean isAdmin = SecurityUtil.isCurrentUserAdmin();
        boolean isPresident = memberService.isPresidentOfClub(currentUserId, clubId);

        if (!isAdmin && !isPresident) {
            throw new AccessDeniedException("Only club president or admin can update club info");
        }

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("The requested club could not be found."));

        if (updateInfo.getName() != null &&
                clubRepository.existsByNameIgnoreCaseAndIdNot(updateInfo.getName(), clubId)) {
            throw new IllegalArgumentException("Club name '" + updateInfo.getName() + "' already exists.");
        }
        validateImageFile(updateInfo.getAvatarUrl());
        validateImageFile(updateInfo.getBackgroundUrl());
        club.setAvatarUrl(processImage(club.getAvatarUrl(), updateInfo.getAvatarUrl()));
        club.setBackgroundUrl(processImage(club.getBackgroundUrl(), updateInfo.getBackgroundUrl()));

        if (updateInfo.getName() != null) {
            conversationSender.sendUpdateConversationRequest(club.getName(), updateInfo.getName(), club.getAvatarUrl());
            club.setName(updateInfo.getName());
        }

        if (updateInfo.getIntroduction() != null)
            club.setIntroduction(updateInfo.getIntroduction());

        Club saved = clubRepository.save(club);

        ClubResponse res = ClubMapper.toResponse(saved);
        applyStatusesMemberAndFollow(res, currentUserId, club.getId());
        return res;
    }

    @Override
    @Transactional
    public ClubResponse deleteClub(UUID clubId) {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("Please log in to continue."));

        boolean isAdmin = SecurityUtil.isCurrentUserAdmin();
        boolean isPresident = memberService.isPresidentOfClub(currentUserId, clubId);

        if (!isAdmin && !isPresident) {
            throw new AccessDeniedException("Only club president or admin can delete club");
        }

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("Club not found"));

        club.setStatus(ClubStatus.DELETED);
        Club saved = clubRepository.save(club);

        ClubResponse res = ClubMapper.toResponse(saved);
        applyStatusesMemberAndFollow(res, currentUserId, club.getId());
        return res;
    }

    @Override
    public List<ClubResponse> getMyClubs() {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not logged in"));

        List<UUID> myClubIds = memberService.getClubIdsUserJoined(currentUserId);

        if (myClubIds.isEmpty())
            return List.of();

        List<Club> clubs = clubRepository.findByIdInAndStatusIn(myClubIds,
                List.of(ClubStatus.ACTIVE, ClubStatus.DRAFT, ClubStatus.TRIAL));

        return clubs.stream()
                .map(club -> {
                    ClubResponse res = ClubMapper.toResponse(club);
                    applyStatusesMemberAndFollow(res, currentUserId, club.getId());
                    return res;
                })
                .toList();
    }

    @Override
    public List<ClubResponse> getManagedClubs() {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not logged in"));

        List<UUID> managedClubIds = memberService.getManagedClub(currentUserId);

        if (managedClubIds.isEmpty())
            return List.of();

        List<Club> clubs = clubRepository.findByIdIn(managedClubIds);

        return clubs.stream()
                .map(club -> {
                    ClubResponse res = ClubMapper.toResponse(club);
                    applyStatusesMemberAndFollow(res, currentUserId, club.getId());
                    return res;
                })
                .toList();

    }

    @Override
    public List<ClubResponse> getFollowedClubs() {
        UUID userId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not login"));

        // Lấy danh sách UUID các club mà user đang follow
        List<UUID> clubIds = followerService.getMyFollowedClubs();

        if (clubIds.isEmpty())
            return List.of();

        // Lấy danh sách Club từ DB
        List<Club> clubs = clubRepository.findByIdIn(clubIds);

        // Chuyển thành ClubResponse và áp dụng trạng thái
        return clubs.stream()
                .map(club -> {
                    ClubResponse res = ClubMapper.toResponse(club);
                    applyStatusesMemberAndFollow(res, userId, club.getId());
                    return res;
                })
                .toList();
    }

    @Override
    public ClubResponse getClubByName(String name) {
        UUID currentUserId = SecurityUtil.getCurrentUserId().orElse(null);
        boolean isAdmin = SecurityUtil.isCurrentUserAdmin();

        Club club = clubRepository.findByName(name)
                .orElseThrow(() -> new NoSuchElementException("Club not found"));

        if (!isAdmin && club.getStatus() == ClubStatus.DELETED) {
            throw new NoSuchElementException("Club not found");
        }

        ClubResponse res = ClubMapper.toResponse(club);
        applyStatusesMemberAndFollow(res, currentUserId, club.getId());
        return res;
    }

    private String processImage(String oldUrl, MultipartFile newFile) {
        if (newFile == null || newFile.isEmpty())
            return oldUrl;

        try {
            if (oldUrl != null && oldUrl.contains("/")) {
                String publicId = oldUrl.substring(oldUrl.lastIndexOf("/") + 1, oldUrl.lastIndexOf('.'));
                cloudinaryService.deleteImage(publicId);
            }
            return cloudinaryService.uploadImage(newFile);

        } catch (Exception e) {
            throw new RuntimeException("Error processing image: " + e.getMessage(), e);
        }
    }

    private void applyStatusesMemberAndFollow(
            ClubResponse res,
            UUID currentUserId,
            UUID clubId) {
        if (currentUserId == null) {
            res.setJoinedStatus("NONE");
            res.setFollowedStatus("NONE");
            return;
        }

        if (memberRequestRepository.existsByUserIdAndClub_IdAndTypeAndStatus(
                currentUserId,
                clubId,
                MemberRequestType.JOIN,
                MemberRequestStatus.PENDING)) {
            res.setJoinedStatus("PENDING");
        } else if (memberRequestRepository.existsByUserIdAndClub_IdAndTypeAndStatus(
                currentUserId,
                clubId,
                MemberRequestType.LEAVE,
                MemberRequestStatus.PENDING)) {
            res.setJoinedStatus("LEAVE_PENDING");
        } else if (memberRepository.existsByUserIdAndClubId(currentUserId, clubId)) {
            res.setJoinedStatus("ACTIVE");
        } else {
            res.setJoinedStatus("NONE");
        }

        res.setFollowedStatus(
                followerService.getFollowStatus(currentUserId, clubId));
    }

    @Override
    public List<ClubResponse> searchClub(String keyword) {
        List<ClubResponse> results = clubSearchService.searchClubAsResponse(keyword);
        return results;
    }

    private void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty())
            return;

        String contentType = file.getContentType();
        if (contentType == null ||
                !(contentType.equals("image/png")
                        || contentType.equals("image/jpeg"))) {
            throw new IllegalArgumentException("Avatar/Background must be PNG or JPEG");
        }
    }
}
