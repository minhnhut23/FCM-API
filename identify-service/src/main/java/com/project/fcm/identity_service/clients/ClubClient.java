package com.project.fcm.identity_service.clients;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.project.fcm.identity_service.dtos.responses.MemberStatisticResponse;

@FeignClient(name = "club-service", url = "${club.service.url}")
public interface ClubClient {

    @GetMapping("/clubs/statistics")
    List<MemberStatisticResponse> getMemberStatistics(
            @RequestParam UUID userId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate);
}
