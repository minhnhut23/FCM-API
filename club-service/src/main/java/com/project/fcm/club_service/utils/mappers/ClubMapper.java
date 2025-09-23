// 📦 utils/ClubMapper.java
package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.requests.ClubInfoRequest;
import com.project.fcm.club_service.dtos.responses.ClubInfoResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.search.ClubSearchResponse;

public class ClubMapper {

    public static ClubInfoResponse toResponse(Club club) {
        ClubInfoResponse res = new ClubInfoResponse();
        res.setId(club.getId());
        res.setName(club.getName());
        res.setIntroduction(club.getIntroduction());
        res.setRule(club.getRule());
        res.setStatus(club.getStatus());
        res.setNumberOfMember(club.getNumberOfMember());
        res.setAvatarURL(club.getAvatarURL());
        res.setBackgroundURL(club.getBackgroundURL());
        res.setCreatedAt(club.getCreatedAt());
        res.setUpdatedAt(club.getUpdatedAt());
        return res;
    }

    public static Club updateClubFromRequest(Club club, ClubInfoRequest req) {
        club.setName(req.getName());
        club.setIntroduction(req.getIntroduction());
        club.setRule(req.getRule());
        club.setAvatarURL(req.getAvatarURL());
        club.setBackgroundURL(req.getBackgroundURL());
        return club;
    }

    public ClubSearchResponse toDocument(Club club) {
        if (club == null)
            return null;
        ClubSearchResponse doc = new ClubSearchResponse();
        doc.setId(club.getId());
        doc.setName(club.getName());
        doc.setIntroduction(club.getIntroduction());
        doc.setNumberOfMember(club.getNumberOfMember());
        doc.setAvatarURL(club.getAvatarURL());
        doc.setBackgroundURL(club.getBackgroundURL());
        return doc;
    }
}
