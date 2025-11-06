// 📦 utils/ClubMapper.java
package com.project.fcm.club_service.utils.mappers;

import com.project.fcm.club_service.dtos.requests.UpdateClubRequest;
import com.project.fcm.club_service.dtos.responses.ClubResponse;
import com.project.fcm.club_service.models.Club;
import com.project.fcm.club_service.search.ClubSearchResponse;

public class ClubMapper {

    // Chuyển từ entity Club sang DTO response
    public static ClubResponse toResponse(Club club) {
        if (club == null)
            return null;

        ClubResponse res = new ClubResponse();
        res.setId(club.getId());
        res.setName(club.getName());
        res.setIntroduction(club.getIntroduction());
        res.setRule(club.getRule());
        res.setStatus(club.getStatus());
        res.setNumberOfMember(club.getNumberOfMember());
        res.setAvatarUrl(club.getAvatarURL());
        res.setBackgroundUrl(club.getBackgroundURL());
        res.setCreatedAt(club.getCreatedAt());

        return res;
    }

    // Cập nhật entity Club từ request DTO
    public static Club updateFromRequest(Club club, UpdateClubRequest req) {
        if (club == null || req == null)
            return club;

        if (req.getName() != null)
            club.setName(req.getName());
        if (req.getIntroduction() != null)
            club.setIntroduction(req.getIntroduction());
        if (req.getRule() != null)
            club.setRule(req.getRule());

        return club;
    }

    // Dành riêng cho dữ liệu lấy từ Elasticsearch
    public static ClubResponse toResponseFromSearch(ClubSearchResponse searchRes) {
        if (searchRes == null)
            return null;

        ClubResponse res = new ClubResponse();
        res.setId(searchRes.getId());
        res.setName(searchRes.getName());
        res.setIntroduction(searchRes.getIntroduction());
        res.setNumberOfMember(searchRes.getNumberOfMember());
        res.setAvatarUrl(searchRes.getAvatarURL());
        res.setBackgroundUrl(searchRes.getBackgroundURL());
        res.setCreatedAt(searchRes.getCreatedAt());
        res.setNumberOfFollowers(searchRes.getNumberOfFollower());
        return res;
    }

    public static ClubResponse fromSearchResponse(ClubSearchResponse searchRes) {
        if (searchRes == null)
            return null;

        ClubResponse res = new ClubResponse();
        res.setId(searchRes.getId());
        res.setName(searchRes.getName());
        res.setIntroduction(searchRes.getIntroduction());
        res.setStatus(searchRes.getStatus());
        res.setNumberOfMember(searchRes.getNumberOfMember());
        res.setAvatarUrl(searchRes.getAvatarURL());
        return res;
    }

    public static ClubSearchResponse toDocument(Club club) {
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
