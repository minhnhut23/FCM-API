package com.project.fcm.club_service.dtos;

import lombok.Data;

@Data
public class ClubFilter {
    private String keyword; // tìm theo tên / giới thiệu
    private String sortBy = "createdAt"; // name | numberOfMember | numberOfFollower | createdAt
    private String direction = "desc"; // asc hoặc desc
}
