package com.project.fcm.identity_service.services;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.project.fcm.identity_service.dtos.responses.UserStatisticsResponse;

public interface UserStatisticsService {

    UserStatisticsResponse getUserStatistics(UUID userId, LocalDate startDate, LocalDate endDate);

    Page<UserStatisticsResponse> getAllUsersStatistics(LocalDate startDate, LocalDate endDate,
            Pageable pageable);
}
