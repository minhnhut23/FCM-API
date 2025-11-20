package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.ClubFilter;
import com.project.fcm.club_service.dtos.requests.UpdateClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.messaging.ConversationSender;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.repositories.ClubRepository;
import com.project.fcm.club_service.services.CloudinaryService;
import com.project.fcm.club_service.services.ClubService;
import com.project.fcm.club_service.services.MemberService;
import com.project.fcm.club_service.utils.SecurityUtil;
import com.project.fcm.club_service.utils.mappers.ClubMapper;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClubServiceImplement implements ClubService {

    private final ClubRepository clubRepository;
    private final CloudinaryService cloudinaryService;
    private final MemberService memberService;
    private final ConversationSender conversationSender;

    @Override
    public Page<ClubResponse> getAllClubs(Pageable pageable, ClubFilter filter) {

        UUID currentUserId = SecurityUtil.getCurrentUserId().orElse(null);

        // 🧠 Tạo Specification để lọc theo keyword nếu có
        Specification<Club> spec = (root, query, cb) -> {
            if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
                String pattern = "%" + filter.getKeyword().toLowerCase() + "%";
                return cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("introduction")), pattern));
            }
            return cb.conjunction();
        };

        // 🧩 Tạo Sort
        Sort sort = Sort.by(
                filter.getDirection().equalsIgnoreCase("asc")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC,
                filter.getSortBy());

        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        // ⚙️ Query DB bằng JPA
        Page<Club> page = clubRepository.findAll(spec, sortedPageable);

        // 🧩 Map sang response và thêm joinedStatus
        List<ClubResponse> responses = page.getContent().stream()
                .map(club -> {
                    ClubResponse res = ClubMapper.toResponse(club);
                    if (currentUserId != null) {
                        String joinedStatus = memberService.getJoinStatus(currentUserId, club.getId());
                        res.setJoinedStatus(joinedStatus);
                    } else {
                        res.setJoinedStatus("NONE");
                    }
                    return res;
                })
                .toList();

        return new PageImpl<>(responses, sortedPageable, page.getTotalElements());
    }

    @Override
    public ClubResponse getClubById(UUID clubId) {
        return clubRepository.findById(clubId)
                .map(ClubMapper::toResponse)
                .orElseThrow(() -> new NoSuchElementException("Club with ID " + clubId + " not found"));
    }

    @Override
    public ClubResponse updateClub(UUID clubId, UpdateClubRequest updateInfo) {
        Club currentInfo = clubRepository.findById(clubId)
                .orElseThrow(() -> new NoSuchElementException("The requested club could not be found."));

        boolean isDuplicate = clubRepository.existsByNameIgnoreCaseAndIdNot(updateInfo.getName(), clubId);
        if (isDuplicate) {
            throw new IllegalArgumentException("Club name '" + updateInfo.getName() + "' already exists.");
        }

        // --- Xử lý ảnh ---
        try {
            // Upload avatar mới nếu có
            if (updateInfo.getAvatarUrl() != null && !updateInfo.getAvatarUrl().isEmpty()) {
                // Xóa avatar cũ nếu có
                if (currentInfo.getAvatarURL() != null) {
                    String oldPublicId = extractPublicIdFromUrl(currentInfo.getAvatarURL());
                    cloudinaryService.deleteImage(oldPublicId);
                }
                // Upload avatar mới
                String newAvatarUrl = cloudinaryService.uploadImage(updateInfo.getAvatarUrl());
                currentInfo.setAvatarURL(newAvatarUrl);
            }

            // Upload background mới nếu có
            if (updateInfo.getBackgroundUrl() != null && !updateInfo.getBackgroundUrl().isEmpty()) {
                // Xóa background cũ nếu có
                if (currentInfo.getBackgroundURL() != null) {
                    String oldPublicId = extractPublicIdFromUrl(currentInfo.getBackgroundURL());
                    cloudinaryService.deleteImage(oldPublicId);
                }
                // Upload background mới
                String newBackgroundUrl = cloudinaryService.uploadImage(updateInfo.getBackgroundUrl());
                currentInfo.setBackgroundURL(newBackgroundUrl);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error while processing images: " + e.getMessage(), e);
        }

        // --- Cập nhật thông tin còn lại ---
        Club updated = ClubMapper.updateFromRequest(currentInfo, updateInfo);

        conversationSender.sendUpdateConversationRequest(
                currentInfo.getName(),
                updated.getName(),
                currentInfo.getAvatarURL());

        return ClubMapper.toResponse(clubRepository.save(updated));
    }

    private String extractPublicIdFromUrl(String imageUrl) {
        try {
            // https://res.cloudinary.com/ddpjrgmfw/image/upload/v1730393123/clubs/abc123.jpg
            String[] parts = imageUrl.split("/");
            String fileName = parts[parts.length - 1]; // abc123.jpg
            return fileName.substring(0, fileName.lastIndexOf('.')); // abc123
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public ClubResponse getClubByName(String name) {

        Club club = clubRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new RuntimeException("Club not found!"));

        return ClubMapper.toResponse(club);
    }

}
