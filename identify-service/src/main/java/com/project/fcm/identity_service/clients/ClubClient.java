package com.project.fcm.identify_service.clients;


import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "club-service", url = "${club.service.url}")
public interface ClubClient {
}
