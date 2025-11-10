package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.CreateVoteRequest;
import com.project.fcm.club_service.dtos.responses.GetVoteResponse;
import com.project.fcm.club_service.dtos.responses.VoteResponse;
import com.project.fcm.club_service.models.*;
import com.project.fcm.club_service.repositories.*;
import com.project.fcm.club_service.services.VoteService;
import com.project.fcm.club_service.utils.mappers.VoteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static co.elastic.clients.elasticsearch.ingest.ProcessorBuilders.foreach;

@Service
@RequiredArgsConstructor
public class VoteServiceResponse implements VoteService {

    private final VoteRepository voteRepository;
    private final VoteQuestionRepository voteQuestionRepository;
    private final VoteOptionRepository voteOptionRepository;
    private final ClubRepository clubRepository;
    private final MemberRepository memberRepository;

    @Override
    public VoteResponse createVote(CreateVoteRequest request, UUID userId, UUID clubId) {
        if(request.getName() == null || request.getName().isBlank()) {
            throw new RuntimeException("Name must not be null!");
        }

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found!"));

        Member member = memberRepository.findByUserIdAndClubId(userId, clubId)
                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

        if(member.getClubRole().getName().equals("member")) {
            throw new RuntimeException("Role invalid!");
        }

        VoteQuestion voteQuestion = new VoteQuestion();
        voteQuestion.setName(request.getName());
        voteQuestion.setClub(club);
        voteQuestion.setIsActive(true);

        List<VoteOption> voteOptions;

        if(request.getIsElection()) {
            List<Member> members = memberRepository.findByClub(club);

            voteOptions = members.stream()
                    .map(mem -> {
                        VoteOption option = new VoteOption();
                        option.setName(mem.getName() + " - " + mem.getCode());
                        option.setQuestion(voteQuestion);
                        return option;
                    })
                    .collect(Collectors.toList());
            voteQuestionRepository.save(voteQuestion);


        } else if(request.getOptions() != null && request.getOptions().size() >= 2){
            voteOptions = request.getOptions().stream()
                    .map(optReq  -> {
                        if (optReq.getName() == null || optReq.getName().isBlank()) {
                            throw new RuntimeException("Option cannot be null!");
                        }

                        VoteOption option = new VoteOption();
                        option.setName(optReq.getName());
                        option.setQuestion(voteQuestion);
                        return option;
                    })
                    .collect(Collectors.toList());
            voteQuestionRepository.save(voteQuestion);

        } else {
            throw new RuntimeException("Option cannot less than 0");
        }

        voteOptions = voteOptionRepository.saveAll(voteOptions);

        return VoteMapper.toVoteResponse(voteQuestion, voteOptions);
    }

    @Override
    public Page<GetVoteResponse> getAllVotesByClub(int page, int size, UUID userId, UUID clubId) {

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found!"));

        memberRepository.findByUserIdAndClubId(userId, clubId)
                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

        Pageable pageable = PageRequest.of(page, size);

        Page<VoteQuestion> votes = voteQuestionRepository.findAllByClubOrderByCreatedAtDesc(club, pageable);

        List<GetVoteResponse> voteResponseList = votes
                .stream()
                .map(VoteMapper::toResponse)
                .toList();

        return new PageImpl<>(voteResponseList, pageable, votes.getTotalElements());
    }

    @Override
    public VoteResponse getVoteById(UUID userId, UUID clubId, UUID voteId) {

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found!"));

        memberRepository.findByUserIdAndClubId(userId, clubId)
                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

        VoteQuestion voteQue = voteQuestionRepository.findByIdAndClubId(voteId, clubId)
                .orElseThrow(() -> new RuntimeException("VoteQuestion not found!"));

        return VoteMapper.mapToVoteResponse(voteQue);
    }

    @Override
    public VoteResponse voting(UUID userId, UUID clubId, UUID voteId, UUID optionId) {

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new RuntimeException("Club not found!"));

        memberRepository.findByUserIdAndClubId(userId, clubId)
                .orElseThrow(() -> new RuntimeException("You are not in club " + club.getName()));

        VoteQuestion voteQue = voteQuestionRepository.findByIdAndClubId(voteId, clubId)
                .orElseThrow(() -> new RuntimeException("Vote Question not found!"));

        VoteOption option = voteOptionRepository.findById(optionId)
                .orElseThrow(() -> new RuntimeException("Vote Option not found!"));

        if(!option.getQuestion().equals(voteQue)) {
            throw new RuntimeException("This Option not below to this Question");
        }

        Vote vote = new Vote();

        vote.setVotedBy(userId);
        vote.setOption(option);

        voteRepository.save(vote);

        return VoteMapper.mapToVoteResponse(voteQue);
    }
}
