//package com.project.fcm.club_service.services.impls;
//
//import com.project.fcm.club_service.dtos.requests.CreateVoteRequest;
//import com.project.fcm.club_service.dtos.requests.UpdateVoteRequest;
//import com.project.fcm.club_service.dtos.requests.VoteOptionRequest;
//import com.project.fcm.club_service.dtos.responses.GetVoteResponse;
//import com.project.fcm.club_service.dtos.responses.VoteResponse;
//import com.project.fcm.club_service.messaging.NotificationSender;
//import com.project.fcm.club_service.models.*;
//import com.project.fcm.club_service.repositories.*;
//import com.project.fcm.club_service.services.VoteService;
//import com.project.fcm.club_service.utils.mappers.VoteMapper;
//import jakarta.transaction.Transactional;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageImpl;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.stereotype.Service;
//
//import java.util.*;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class VoteServiceImplement implements VoteService {
//
//    private final VoteRepository voteRepository;
//    private final VoteQuestionRepository voteQuestionRepository;
//    private final VoteOptionRepository voteOptionRepository;
//    private final ClubRepository clubRepository;
//    private final MemberRepository memberRepository;
//    private final NotificationSender notificationSender;
//
//    @Override
//    @Transactional
//    public VoteResponse createVote(CreateVoteRequest request, UUID userId, UUID clubId) {
//        if (request.getName() == null || request.getName().isBlank()) {
//            throw new RuntimeException("Name must not be null!");
//        }
//
//        Club club = clubRepository.findById(clubId)
//                .orElseThrow(() -> new RuntimeException("Club not found!"));
//
//        Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
//                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));
//
//        if (member.getClubRole().getName().equals("member")) {
//            throw new RuntimeException("Role invalid!");
//        }
//
//        VoteQuestion voteQuestion = new VoteQuestion();
//        voteQuestion.setName(request.getName());
//        voteQuestion.setClub(club);
//        voteQuestion.setIsActive(true);
//
//        List<VoteOption> voteOptions;
//
//        if (request.getIsElection()) {
//            List<Member> members = memberRepository.findByClub(club);
//
//            voteOptions = members.stream()
//                    .map(mem -> {
//                        VoteOption option = new VoteOption();
//                        option.setName(mem.getName() + " - " + mem.getCode());
//                        option.setQuestion(voteQuestion);
//                        return option;
//                    })
//                    .collect(Collectors.toList());
//            voteQuestionRepository.save(voteQuestion);
//
//        } else if (request.getOptions() != null && request.getOptions().size() >= 2) {
//
//            List<VoteOptionRequest> optionRequests = request.getOptions();
//
//            for (VoteOptionRequest opt : optionRequests) {
//                if (opt.getName() == null || opt.getName().isBlank()) {
//                    throw new RuntimeException("Option name cannot be null or blank!");
//                }
//            }
//
//            Set<String> uniqueNames = new HashSet<>();
//            for (VoteOptionRequest opt : optionRequests) {
//                String lower = opt.getName().trim().toLowerCase();
//                if (!uniqueNames.add(lower)) {
//                    throw new RuntimeException("Duplicate option name: " + opt.getName());
//                }
//            }
//
//            voteOptions = optionRequests.stream()
//                    .map(optReq -> {
//                        VoteOption option = new VoteOption();
//                        option.setName(optReq.getName().trim());
//                        option.setQuestion(voteQuestion);
//                        return option;
//                    })
//                    .collect(Collectors.toList());
//
//            voteQuestionRepository.save(voteQuestion);
//
//        } else {
//            throw new RuntimeException("Option cannot less than 2");
//        }
//
//        voteOptionRepository.saveAll(voteOptions);
//
//        List<Member> members = memberRepository.findByClub(club);
//        for (Member m : members) {
//            notificationSender.sendNotification(
//                    m.getUserId(),
//                    member.getName() + " has created a new vote: " + voteQuestion.getName() + ". Go vote!",
//                    ""
//            );
//        }
//
//
//
//        return VoteMapper.mapToVoteResponse(voteQuestion, userId);
//    }
//
//    @Override
//    public Page<GetVoteResponse> getAllVotesByClub(int page, int size, UUID userId, UUID clubId) {
//
//        Club club = clubRepository.findById(clubId)
//                .orElseThrow(() -> new RuntimeException("Club not found!"));
//
//        memberRepository.findByUserIdAndClubId(userId, clubId)
//                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));
//
//        Pageable pageable = PageRequest.of(page, size);
//
//        Page<VoteQuestion> votes = voteQuestionRepository.findAllByClubOrderByCreatedAtDesc(club, pageable);
//
//        List<GetVoteResponse> voteResponseList = votes
//                .stream()
//                .map(VoteMapper::toResponse)
//                .toList();
//
//        return new PageImpl<>(voteResponseList, pageable, votes.getTotalElements());
//    }
//
//    @Override
//    public VoteResponse getVoteById(UUID userId, UUID clubId, UUID voteId) {
//
//        Club club = clubRepository.findById(clubId)
//                .orElseThrow(() -> new RuntimeException("Club not found!"));
//
//        memberRepository.findByUserIdAndClubId(userId, clubId)
//                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));
//
//        VoteQuestion voteQue = voteQuestionRepository.findByIdAndClubId(voteId, clubId)
//                .orElseThrow(() -> new RuntimeException("VoteQuestion not found!"));
//
//        return VoteMapper.mapToVoteResponse(voteQue, userId);
//    }
//
//    @Override
//    @Transactional
//    public VoteResponse voting(UUID userId, UUID clubId, UUID voteId, UUID optionId) {
//
//        Club club = clubRepository.findById(clubId)
//                .orElseThrow(() -> new RuntimeException("Club not found!"));
//
//        memberRepository.findByUserIdAndClubId(userId, clubId)
//                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));
//
//        VoteQuestion voteQue = voteQuestionRepository.findByIdAndClubId(voteId, clubId)
//                .orElseThrow(() -> new RuntimeException("Vote Question not found!"));
//
//        VoteOption option = voteOptionRepository.findById(optionId)
//                .orElseThrow(() -> new RuntimeException("Vote Option not found!"));
//
//        if (!option.getQuestion().equals(voteQue)) {
//            throw new RuntimeException("This Option not below to this Question");
//        }
//
//        Optional<Vote> existingVote = voteRepository.findByVotedByAndOption_Question_Id(userId, voteId);
//
//        existingVote.ifPresent(voteRepository::delete);
//
//        Vote vote = new Vote();
//
//        vote.setVotedBy(userId);
//        vote.setOption(option);
//
//        voteRepository.save(vote);
//
//        return VoteMapper.mapToVoteResponse(voteQue, userId);
//    }
//
//    @Override
//    @Transactional
//    public VoteResponse updateVoteOption(UUID userId, UUID clubId, UUID voteId, UpdateVoteRequest request) {
//
//        Club club = clubRepository.findById(clubId)
//                .orElseThrow(() -> new RuntimeException("Club not found!"));
//
//        Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
//                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));
//
//        if (member.getClubRole().getName().equalsIgnoreCase("member")) {
//            throw new RuntimeException("Role invalid!");
//        }
//
//        VoteQuestion voteQue = voteQuestionRepository.findByIdAndClubId(voteId, clubId)
//                .orElseThrow(() -> new RuntimeException("Vote Question not found!"));
//
//        if (request.getIsActive() != voteQue.getIsActive() && request.getIsActive() != null) {
//            voteQue.setIsActive(request.getIsActive());
//        }
//
//        if (request.getNewOptions() != null) {
//
//            List<String> existingNames = voteQue.getOptions()
//                    .stream()
//                    .map(opt -> opt.getName().trim().toLowerCase())
//                    .collect(Collectors.toList());
//
//            List<VoteOptionRequest> optionRequests = request.getNewOptions();
//
//            for (VoteOptionRequest opt : optionRequests) {
//                if (opt.getName() == null || opt.getName().isBlank()) {
//                    throw new RuntimeException("Option name cannot be null or blank!");
//                }
//            }
//
//            List<String> newNames = optionRequests.stream()
//                    .map(opt -> opt.getName().trim().toLowerCase())
//                    .collect(Collectors.toList());
//
//            Set<String> duplicatesInNew = newNames.stream()
//                    .filter(name -> Collections.frequency(newNames, name) > 1)
//                    .collect(Collectors.toSet());
//            if (!duplicatesInNew.isEmpty()) {
//                throw new RuntimeException("Duplicate option names in new options: " + duplicatesInNew);
//            }
//
//            Set<String> duplicatesWithExisting = newNames.stream()
//                    .filter(existingNames::contains)
//                    .collect(Collectors.toSet());
//            if (!duplicatesWithExisting.isEmpty()) {
//                throw new RuntimeException("Option names already exist: " + duplicatesWithExisting);
//            }
//
//            List<VoteOption> newOptions = optionRequests.stream()
//                    .map(optReq -> {
//                        VoteOption option = new VoteOption();
//                        option.setName(optReq.getName());
//                        option.setQuestion(voteQue);
//                        return option;
//                    })
//                    .collect(Collectors.toList());
//
//            voteOptionRepository.saveAll(newOptions);
//            voteQue.getOptions().addAll(newOptions);
//        }
//
//        voteQuestionRepository.save(voteQue);
//
//        return VoteMapper.mapToVoteResponse(voteQue, userId);
//    }
//}
