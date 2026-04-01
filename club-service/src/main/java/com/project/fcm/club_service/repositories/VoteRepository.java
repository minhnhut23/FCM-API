//package com.project.fcm.club_service.repositories;
//
//import com.project.fcm.club_service.models.Vote;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.Optional;
//import java.util.UUID;
//
//public interface VoteRepository extends JpaRepository<Vote, UUID> {
//    Optional<Vote> findByVotedByAndOption_Question_Id(UUID userId, UUID questionId);
//}
