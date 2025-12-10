package com.project.fcm.club_service.utils.mappers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.fcm.club_service.dtos.requests.CreateClubRequest;
import com.project.fcm.club_service.dtos.requests.MemberRequest;
import com.project.fcm.club_service.dtos.responses.CreateClubResponse;
import com.project.fcm.club_service.dtos.responses.DocumentResponse;
import com.project.fcm.club_service.dtos.responses.MemberResponse;
import com.project.fcm.club_service.models.*;
import com.project.fcm.club_service.models.enums.CreateClubStatus;
import com.project.fcm.club_service.models.enums.MemberStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class CreateClubMapper {

        private static final ObjectMapper objectMapper = new ObjectMapper();

        // ----- MEMBER -----
        public static List<MemberRequest> parseMembersJson(String membersJson) {
                if (membersJson == null || membersJson.isEmpty())
                        return new ArrayList<>();
                try {
                        return objectMapper.readValue(membersJson, new TypeReference<List<MemberRequest>>() {
                        });
                } catch (JsonProcessingException e) {
                        throw new RuntimeException("Failed to parse membersJson", e);
                }
        }

        public static List<Member> toDraftMemberList(List<MemberRequest> requests, Club club) {
                if (requests == null)
                        return new ArrayList<>();

                return requests.stream()
                                .map(r -> {
                                        ClubRole role = null;
                                        if (r.getRoleId() != null) {
                                                role = new ClubRole();
                                                role.setId(r.getRoleId());
                                        }
                                        return Member.builder()
                                                        .userId(r.getUserId())
                                                        .clubRole(role)
                                                        .status(MemberStatus.DRAFT)
                                                        .club(club)
                                                        .build();
                                })
                                .collect(Collectors.toList());
        }

        public static String membersToJson(List<MemberRequest> memberRequests) {
                try {
                        return objectMapper.writeValueAsString(memberRequests);
                } catch (JsonProcessingException e) {
                        throw new RuntimeException("Failed to convert members to JSON", e);
                }
        }

        public static List<MemberRequest> jsonToMemberRequests(String json) {
                if (json == null || json.isEmpty())
                        return new ArrayList<>();
                try {
                        return objectMapper.readValue(json, new TypeReference<List<MemberRequest>>() {
                        });
                } catch (JsonProcessingException e) {
                        throw new RuntimeException("Failed to parse members JSON", e);
                }
        }

        public static List<MemberResponse> toMemberResponses(List<MemberRequest> memberRequests) {
                if (memberRequests == null)
                        return new ArrayList<>();

                return memberRequests.stream()
                                .map(mr -> MemberResponse.builder()
                                                .userId(mr.getUserId())
                                                .clubRole(mr.getRoleId() != null ? mr.getRoleId().toString() : null)
                                                .status(MemberStatus.DRAFT.name())
                                                .build())
                                .collect(Collectors.toList());
        }

        // ----- DOCUMENT -----
        public static List<DocumentResponse> toDocumentResponses(List<ClubDocument> docs) {
                if (docs == null)
                        return new ArrayList<>();
                return docs.stream()
                                .map(d -> DocumentResponse.builder()
                                                .fileName(d.getFileName())
                                                .fileURL(d.getFileURL())
                                                .fileType(d.getFileType())
                                                .type(d.getType() != null ? d.getType().name() : null)
                                                .build())
                                .collect(Collectors.toList());
        }

        // ----- CREATE CLUB -----
        public static CreateClubForm fromRequest(CreateClubRequest request, UUID founderId, Club club,
                        List<ClubDocument> documents,
                        String avatarUrl) {

                // lưu trực tiếp member JSON
                String membersJson = request.getMembersJson();

                return CreateClubForm.builder()
                                .name(request.getName())
                                .introduction(request.getIntroduction())
                                .purpose(request.getPurpose())
                                .rule(request.getRuleText())
                                .avatarURL(avatarUrl)
                                .status(CreateClubStatus.PENDING) // set trạng thái sau
                                .founderId(founderId)
                                .club(club)
                                .documents(documents)
                                .draftMembersJson(membersJson)
                                .build();
        }

        public static CreateClubResponse toResponse(CreateClubForm form) {
                List<MemberRequest> memberRequests = jsonToMemberRequests(form.getDraftMembersJson());

                return CreateClubResponse.builder()
                                .id(form.getId())
                                .name(form.getName())
                                .introduction(form.getIntroduction())
                                .rule(form.getRule())
                                .avatarUrl(form.getAvatarURL())
                                .status(form.getStatus() != null ? form.getStatus().name() : null)
                                .founderId(form.getFounderId())
                                .clubId(form.getClub() != null ? form.getClub().getId() : null)
                                .documents(toDocumentResponses(form.getDocuments()))
                                .members(toMemberResponses(memberRequests))
                                .createdAt(form.getCreatedAt())
                                .updatedAt(form.getUpdatedAt())
                                .build();
        }

        public static CreateClubResponse toBasicResponse(CreateClubForm form) {
                return CreateClubResponse.builder()
                                .id(form.getId())
                                .name(form.getName())
                                .introduction(form.getIntroduction())
                                .rule(form.getRule())
                                .avatarUrl(form.getAvatarURL())
                                .purpose(form.getPurpose())
                                .status(form.getStatus() != null ? form.getStatus().name() : null)
                                .founderId(form.getFounderId())
                                .clubId(form.getClub() != null ? form.getClub().getId() : null)
                                .createdAt(form.getCreatedAt())
                                .updatedAt(form.getUpdatedAt())
                                .build();
        }

}
