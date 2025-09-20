package com.project.fcm.club_service.seed;

import com.project.fcm.club_service.dtos.requests.CreateClubSampleRequest;
import com.project.fcm.club_service.dtos.requests.CreateMemberSampleRequest;

import java.util.List;

public class ClubData {
    public static List<CreateClubSampleRequest> sampleClubs() {
        return List.of(
                new CreateClubSampleRequest(
                        "",
                        "",
                        List.of(
                                new CreateMemberSampleRequest(
                                        "",
                                        ""
                                ),
                                new CreateMemberSampleRequest(
                                        "",
                                        ""
                                )
                        )
                ),
                new CreateClubSampleRequest(
                        "",
                        "",
                        List.of(
                                new CreateMemberSampleRequest(
                                        "",
                                        ""
                                ),
                                new CreateMemberSampleRequest(
                                        "",
                                        ""
                                )
                        )
                )
        );
    }
}
