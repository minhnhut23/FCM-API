//package com.project.fcm.club_service.repositories;
//
//import com.project.fcm.club_service.models.Club;
//import com.project.fcm.club_service.models.VoteQuestion;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.Optional;
//import java.util.UUID;
//
//public interface VoteQuestionRepository extends JpaRepository<VoteQuestion, UUID> {
//    Page<VoteQuestion> findAllByClubOrderByCreatedAtDesc(Club club, Pageable pageable);
//    Optional<VoteQuestion> findByIdAndClubId(UUID voteQuestionId, UUID clubId);
//}
