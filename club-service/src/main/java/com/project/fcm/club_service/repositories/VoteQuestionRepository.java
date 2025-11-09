package com.project.fcm.club_service.repositories;

import com.project.fcm.club_service.models.VoteQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VoteQuestionRepository extends JpaRepository<VoteQuestion, UUID> {
}
