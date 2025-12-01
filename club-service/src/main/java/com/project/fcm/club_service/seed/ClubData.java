package com.project.fcm.club_service.seed;

import com.project.fcm.club_service.dtos.requests.CreateClubSampleRequest;
import com.project.fcm.club_service.dtos.requests.CreateMemberSampleRequest;

import java.util.List;

public class ClubData {
    public static List<CreateClubSampleRequest> sampleClubs() {
        return List.of(
                new CreateClubSampleRequest(
                        "F-Coder",
                        "Coder",
                        List.of(
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.101@gmail.com",
                                        "president"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.3@gmail.com",
                                        "Vice President"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.103@gmail.com",
                                        "treasurer"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.105@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.7@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.9@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.111@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.108@gmail.com",
                                        "member"
                                )
                        )
                ),
                new CreateClubSampleRequest(
                        "F-Art",
                        "cook comm",
                        List.of(
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.1@gmail.com",
                                        "president"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.102@gmail.com",
                                        "Vice President"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.5@gmail.com",
                                        "treasurer"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.6@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.107@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.109@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.11@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.112@gmail.com",
                                        "member"
                                )
                        )
                ),  new CreateClubSampleRequest(
                        "F-JPC",
                        "Wibu ye yeah",
                        List.of(
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.2@gmail.com",
                                        "president"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.4@gmail.com",
                                        "Vice President"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.104@gmail.com",
                                        "treasurer"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.106@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.8@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.110@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.10@gmail.com",
                                        "member"
                                ),
                                new CreateMemberSampleRequest(
                                        "clone.vyvy.12@gmail.com",
                                        "member"
                                )
                        )
                )
        );
    }
}
