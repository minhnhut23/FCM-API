package com.project.fcm.identity_service.services.impls;

import com.project.fcm.identity_service.clients.ClubClient;
import com.project.fcm.identity_service.clients.EventClient;
import com.project.fcm.identity_service.dtos.responses.EventStatisticsResponse;
import com.project.fcm.identity_service.dtos.responses.MemberStatisticResponse;
import com.project.fcm.identity_service.dtos.responses.UserResponse;
import com.project.fcm.identity_service.dtos.responses.UserStatisticsResponse;
import com.project.fcm.identity_service.models.User;
import com.project.fcm.identity_service.repositories.RoleRepository;
import com.project.fcm.identity_service.repositories.UserRepository;
import com.project.fcm.identity_service.services.UserStatisticsService;
import com.project.fcm.identity_service.utils.SecurityUtil;
import com.project.fcm.identity_service.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserStatisticsServiceImplement implements UserStatisticsService {

        private final ClubClient clubClient;
        private final EventClient eventClient;
        private final UserService userService;
        private final UserRepository userRepository;
        private final RoleRepository roleRepository;

        /**
         * Thống kê 1 user
         */
        @Override
        public UserStatisticsResponse getUserStatistics(UUID userId, LocalDate startDate, LocalDate endDate) {
                // 1. Check admin
                if (!SecurityUtil.isCurrentUserAdmin()) {
                        throw new AccessDeniedException("Only admin can view user statistics");
                }

                // 2. Check thời gian hợp lệ
                if (startDate.isAfter(endDate)) {
                        throw new IllegalArgumentException("Start date must be before or equal to end date");
                }

                // 3. Lấy dữ liệu từ các microservice
                List<MemberStatisticResponse> memberStats = clubClient.getMemberStatistics(userId, startDate, endDate);
                EventStatisticsResponse eventStats = eventClient.getUserEventStatistics(userId, startDate, endDate);
                UserResponse userInfo = userService.findUserById(userId);

                // 4. Build response
                return UserStatisticsResponse.builder()
                                .userId(userId)
                                .name(userInfo.getName())
                                .code(userInfo.getCode())
                                .memberStatistics(memberStats)
                                .eventStatistics(eventStats)
                                .build();
        }

        /**
         * Thống kê tất cả users với paging
         */
        @Override
        public Page<UserStatisticsResponse> getAllUsersStatistics(LocalDate startDate, LocalDate endDate,
                        Pageable pageable) {

                if (startDate == null || endDate == null) {
                        throw new IllegalArgumentException("startDate and endDate are required");
                }

                if (!SecurityUtil.isCurrentUserAdmin()) {
                        throw new AccessDeniedException("Only admin can view statistics");
                }

                if (startDate.isAfter(endDate)) {
                        throw new IllegalArgumentException("startDate must be before or equal to endDate");
                }

                // 3. Lấy page user không bao gồm admin
                Page<User> userPage = userRepository.findByRole(roleRepository.findByName("student"), pageable);

                // 4. Map sang UserStatisticsResponse và in debug
                List<UserStatisticsResponse> content = userPage.getContent().stream()
                                .map(user -> {
                                        UUID userId = user.getId();
                                        System.out.println("DEBUG: Processing userId = " + userId + ", name = "
                                                        + user.getName());

                                        // Gọi clubClient lấy member statistics
                                        List<MemberStatisticResponse> memberStats = clubClient
                                                        .getMemberStatistics(userId, startDate, endDate);
                                        System.out.println(
                                                        "DEBUG: memberStats for user " + userId + " = " + memberStats);

                                        // Gọi eventClient lấy event statistics
                                        EventStatisticsResponse eventStats = eventClient
                                                        .getUserEventStatistics(userId, startDate, endDate);

                                        return UserStatisticsResponse.builder()
                                                        .userId(userId)
                                                        .name(user.getName())
                                                        .code(user.getCode())
                                                        .memberStatistics(memberStats)
                                                        .eventStatistics(eventStats)
                                                        .build();
                                })
                                .toList();

                // 5. Trả về Page
                return new PageImpl<>(content, pageable, userPage.getTotalElements());
        }

}
