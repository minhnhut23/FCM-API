package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.ClubFilter;
import com.project.fcm.club_service.dtos.requests.UpdateClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.models.enums.ClubStatus;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.repositories.MemberRepository;
import com.project.fcm.club_service.search.ClubSearchResponse;
import com.project.fcm.club_service.search.ClubSearchService;
import com.project.fcm.club_service.services.CloudinaryService;
import com.project.fcm.club_service.services.ClubService;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.ClubMapper;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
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
    private final ClubSearchService clubSearchService;
    private final MemberRepository memberRepository;
    private final ConversationSender conversationSender;

    @Override
    public Page<ClubResponse> getAllClubs(Pageable pageable, ClubFilter filter) {
        UUID currentUserId = SecurityUtil.getCurrentUserId().orElse(null);
        boolean isAdmin = SecurityUtil.isCurrentUserAdmin();

        Page<Club> page;

        // =========== 1. Không có keyword => xử lý y như cũ ===========
        if (filter.getKeyword() == null || filter.getKeyword().isBlank()) {
            page = isAdmin
                    ? clubRepository.findAll(pageable)
                    : clubRepository.findByStatusIn(
                            List.of(ClubStatus.ACTIVE, ClubStatus.TRIAL), pageable);
        }

        // =========== 2. Có keyword => dùng ES + DB filter ===========
        else {
            String keyword = filter.getKeyword();

            // 🔥 dùng ElasticSearch để lấy danh sách CLB phù hợp keyword
            List<ClubSearchResponse> esResults = clubSearchService.searchClub(keyword);

            List<UUID> ids = esResults.stream()
                    .map(ClubSearchResponse::getId)
                    .toList();

            if (ids.isEmpty()) {
                return Page.empty(pageable);
            }

            // 🔥 admin → trả về tất cả club matching keyword
            if (isAdmin) {
                page = clubRepository.findByIdIn(ids, pageable);
            }
            // 🔥 user thường → chỉ trả về ACTIVE
            else {
                page = clubRepository.findByIdInAndStatusIn(ids,
                        List.of(ClubStatus.ACTIVE, ClubStatus.TRIAL), pageable);
            }
        }

        // Mapping user có vào clb chưa
        List<ClubResponse> responses = page.getContent().stream()
                .map(club -> {
                    ClubResponse res = ClubMapper.toResponse(club);
                    res.setJoinedStatus(
                            currentUserId != null
                                    ? memberService.getJoinStatus(currentUserId, club.getId())
                                    : "NONE");
                    return res;
                }).toList();

        return new PageImpl<>(responses, pageable, page.getTotalElements());
    }

    @Override
    public ClubResponse getClubById(UUID clubId) {
        UUID currentUserId = SecurityUtil.getCurrentUserId().orElse(null);
        boolean isAdmin = SecurityUtil.isCurrentUserAdmin();

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("Club with ID " + clubId + " not found"));

        if (!isAdmin && (club.getStatus() == ClubStatus.DELETED)) {
            throw new NoSuchElementException("Club with ID " + clubId + " not found");
        }

        ClubResponse res = ClubMapper.toResponse(club);
        res.setJoinedStatus(currentUserId != null ? memberService.getJoinStatus(currentUserId, club.getId()) : "NONE");
        return res;
    }

    @Override
    public ClubResponse updateClub(UUID clubId, UpdateClubRequest updateInfo) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("The requested club could not be found."));

        if (updateInfo.getName() != null &&
                clubRepository.existsByNameIgnoreCaseAndIdNot(updateInfo.getName(), clubId)) {
            throw new IllegalArgumentException("Club name '" + updateInfo.getName() + "' already exists.");
        }

        club.setAvatarURL(processImage(club.getAvatarURL(), updateInfo.getAvatarUrl()));
        club.setBackgroundURL(processImage(club.getBackgroundURL(), updateInfo.getBackgroundUrl()));

        if (updateInfo.getName() != null){
            conversationSender.sendUpdateConversationRequest(club.getName(), updateInfo.getName(), club.getAvatarURL());
            club.setName(updateInfo.getName());
        }

        if (updateInfo.getIntroduction() != null)
            club.setIntroduction(updateInfo.getIntroduction());

        Club saved = clubRepository.save(club);
        return ClubMapper.toResponse(saved);
    }

    private String processImage(String oldUrl, MultipartFile newBase64) {
        if (newBase64 == null || newBase64.isEmpty())
            return oldUrl;
        try {
            if (oldUrl != null) {
                String oldPublicId = extractPublicIdFromUrl(oldUrl);
                cloudinaryService.deleteImage(oldPublicId);
            }
            return cloudinaryService.uploadImage(newBase64);
        } catch (Exception e) {
            throw new RuntimeException("Error processing image: " + e.getMessage(), e);
        }
    }

    private String extractPublicIdFromUrl(String imageUrl) {
        try {
            String[] parts = imageUrl.split("/");
            String fileName = parts[parts.length - 1];
            return fileName.substring(0, fileName.lastIndexOf('.'));
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    @Transactional
    public ClubResponse deleteClub(UUID clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("Club not found"));

        club.setStatus(ClubStatus.DELETED);
        Club saved = clubRepository.save(club);

        return ClubMapper.toResponse(saved);
    }

    @Override
    public List<ClubResponse> getMyClubs() {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not logged in"));

        List<UUID> myClubIds = memberService.getClubIdsUserJoined(currentUserId);

        if (myClubIds.isEmpty()) {
            return List.of();
        }

        List<Club> clubs = clubRepository.findByIdInAndStatusIn(myClubIds,
                List.of(ClubStatus.ACTIVE, ClubStatus.DRAFT, ClubStatus.TRIAL));

        return clubs.stream()
                .map(club -> {
                    ClubResponse res = ClubMapper.toResponse(club);
                    res.setJoinedStatus(memberService.getJoinStatus(currentUserId, club.getId()));
                    return res;
                })
                .toList();
    }

    @Override
    public List<ClubResponse> getManagedClubs() {
        UUID currentUserId = SecurityUtil.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not logged in"));

        List<UUID> managedClubIds = memberRepository
                .findByUserIdAndClubRole_NameIgnoreCaseNot(currentUserId, "MEMBER")
                .stream()
                .map(m -> m.getClub().getId())
                .distinct()
                .toList();

        if (managedClubIds.isEmpty()) {
            return List.of();
        }

        List<Club> clubs = clubRepository.findByIdInAndStatusIn(
                managedClubIds,
                List.of(ClubStatus.ACTIVE, ClubStatus.DRAFT, ClubStatus.TRIAL));

        return clubs.stream()
                .map(club -> {
                    ClubResponse res = ClubMapper.toResponse(club);
                    res.setJoinedStatus(memberService.getJoinStatus(currentUserId, club.getId()));
                    return res;
                })
                .toList();
    }

    @Override
    public ClubResponse getClubByName(String name) {

        return ClubMapper.toResponse(clubRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Club not found")));
    }

}
