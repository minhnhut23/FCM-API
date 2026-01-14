package com.project.fcm.identity_service.clients;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.project.fcm.identity_service.dtos.responses.MemberStatisticResponse;

@FeignClient(name = "club-service", url = "${club.service.url}")
public interface ClubClient {

    @GetMapping("/clubs/statistics")
    List<MemberStatisticResponse> getMemberStatistics(
            @RequestParam UUID userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate);
}
