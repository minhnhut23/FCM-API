package com.project.fcm.identity_service.controllers;

import com.project.fcm.identity_service.dtos.responses.UserStatisticsResponse;
import com.project.fcm.identity_service.services.UserStatisticsService;
import com.project.fcm.identity_service.utils.SecurityUtil;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/users/statistics")
@RequiredArgsConstructor
public class UserStatisticsController {

    private final UserStatisticsService userStatisticsService;

    /**
     * Thống kê 1 user
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserStatisticsResponse> getUserStatistics(
            @PathVariable UUID userId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can view statistics");
        }

        if (startDate.isAfter(endDate)) {
            return ResponseEntity.badRequest()
                    .body(null);
        }

        UserStatisticsResponse stats = userStatisticsService.getUserStatistics(userId, startDate, endDate);
        return ResponseEntity.ok(stats);
    }

    /**
     * Thống kê tất cả user với paging
     */
    @GetMapping
    public ResponseEntity<Page<UserStatisticsResponse>> getAllUsersStatistics(
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable) {

        // In ra debug
        System.out.println("Received startDate: " + startDate);
        System.out.println("Received endDate: " + endDate);

        if (!SecurityUtil.isCurrentUserAdmin()) {
            throw new AccessDeniedException("Only admin can view statistics");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be before or equal to endDate");
        }

        Page<UserStatisticsResponse> stats = userStatisticsService.getAllUsersStatistics(startDate, endDate, pageable);
        return ResponseEntity.ok(stats);
    }

}
