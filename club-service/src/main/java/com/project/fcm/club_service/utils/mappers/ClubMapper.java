// 📦 utils/ClubMapper.java
package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.requests.ClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.models.Club;

public class ClubMapper {

    public static ClubResponse toResponse(Club club) {
        ClubResponse res = new ClubResponse();
        res.setId(club.getId());
        res.setName(club.getName());
        res.setIntroduction(club.getIntroduction());
        res.setStatus(club.getStatus());
        res.setNumberOfMember(club.getNumberOfMember());
        res.setAvatarURL(club.getAvatarURL());
        res.setBackgroundURL(club.getBackgroundURL());
        res.setCreatedAt(club.getCreatedAt());
        res.setUpdatedAt(club.getUpdatedAt());
        return res;
    }

    public static void updateClubFromRequest(Club club, ClubRequest req) {
        club.setName(req.getName());
        club.setIntroduction(req.getIntroduction());
        club.setStatus(req.getStatus());
        club.setNumberOfMember(req.getNumberOfMember());
        club.setAvatarURL(req.getAvatarURL());
        club.setBackgroundURL(req.getBackgroundURL());
    }
}
