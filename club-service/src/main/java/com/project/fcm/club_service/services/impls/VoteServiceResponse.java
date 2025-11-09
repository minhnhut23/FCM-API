package com.project.fcm.club_service.services.impls;

import com.project.fcm.club_service.dtos.requests.CreateVoteRequest;
import com.project.fcm.club_service.dtos.responses.VoteResponse;
import com.project.fcm.club_service.models.*;
import com.project.fcm.club_service.repositories.*;
import com.project.fcm.club_service.services.VoteService;
import com.project.fcm.club_service.utils.mappers.VoteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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

        VoteQuestion voteQuestion = new VoteQuestion();
        voteQuestion.setName(request.getName());
        voteQuestion.setClub(club);
        voteQuestion.setIsActive(true);

        List<VoteOption> voteOptions = new ArrayList<>();

        if(request.getIsElection()) {
            List<Member> members = memberRepository.findByClub(club);

            voteOptions = members.stream()
                    .map(member -> {
                        VoteOption option = new VoteOption();
                        option.setName(member.getName());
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
}
