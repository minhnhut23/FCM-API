package com.project.fcm.event_service.repositories;

import com.project.fcm.event_service.models.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LocationRepository extends JpaRepository<Location, UUID> {
    // Có thể thêm các query tuỳ chỉnh nếu cần
}
