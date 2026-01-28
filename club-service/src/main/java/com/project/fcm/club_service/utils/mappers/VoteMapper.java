//package com.project.fcm.club_service.utils.mappers;
//
//import com.project.fcm.club_service.dtos.responses.GetVoteResponse;
//import com.project.fcm.club_service.dtos.responses.VoteResponse;
//import com.project.fcm.club_service.dtos.responses.VoteResultResponse;
//import com.project.fcm.club_service.models.VoteOption;
//import com.project.fcm.club_service.models.VoteQuestion;
//
//import java.util.UUID;
//import java.util.stream.Collectors;
//import java.util.List;
//
//public class VoteMapper {
//    public static VoteResponse toVoteResponse(VoteQuestion voteQuestion, List<VoteOption> voteOptions) {
//        VoteResponse response = new VoteResponse();
//        response.setId(voteQuestion.getId());
//        response.setName(voteQuestion.getName());
//        response.setActive(voteQuestion.getIsActive());
//
//        List<VoteResultResponse> results = voteOptions.stream()
//                .map(option -> {
//                    VoteResultResponse res = new VoteResultResponse();
//                    res.setId(option.getId());
//                    res.setName(option.getName());
//                    return res;
//                })
//                .collect(Collectors.toList());
//
//        response.setResults(results);
//        return response;
//    }
//
//    public static GetVoteResponse toResponse(VoteQuestion voteQuestion) {
//        GetVoteResponse response = new GetVoteResponse();
//        response.setId(voteQuestion.getId());
//        response.setName(voteQuestion.getName());
//        response.setIsActive(voteQuestion.getIsActive());
//        return response;
//    }
//
//    public static VoteResponse mapToVoteResponse(VoteQuestion question, UUID userId) {
//        VoteResponse response = new VoteResponse();
//        response.setId(question.getId());
//        response.setName(question.getName());
//        response.setActive(question.getIsActive());
//
//        List<VoteResultResponse> results = question.getOptions().stream()
//                .map(opt -> {
//                    int voteCount = opt.getVote() != null ? opt.getVote().size() : 0;
//
//                    boolean selected = opt.getVote()
//                            .stream()
//                            .anyMatch(v -> v.getVotedBy().equals(userId));
//
//                    return new VoteResultResponse(
//                            opt.getId(),
//                            opt.getName(),
//                            voteCount,
//                            selected
//                    );
//                })
//                .collect(Collectors.toList());
//
//        response.setResults(results);
//        return response;
//    }
//}
