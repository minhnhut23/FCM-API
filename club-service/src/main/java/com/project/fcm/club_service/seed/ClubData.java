package com.project.fcm.club_service.seed;

import com.project.fcm.club_service.dtos.requests.*;

import java.util.Arrays;
import java.util.Collections;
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
                        ),
                        List.of(
                                new CreateTransactionRequest(
                                        "New member registration fee (Jane)",
                                        "100000"
                                ),
                                new CreateTransactionRequest(
                                        "Sale of club t-shirts (Batch 1)",
                                        "300000"
                                ),
                                new CreateTransactionRequest(
                                        "Small donation from alumni",
                                        "200000"
                                ),
                                new CreateTransactionRequest(
                                        "Workshop participation fee collection",
                                        "100000"
                                ),
                                new CreateTransactionRequest(
                                        "Quarterly membership fee (Group A)",
                                        "500000"
                                ),
                                new CreateTransactionRequest("Printing club meeting minutes",
                                        "-100000"
                                ),
                                new CreateTransactionRequest(
                                        "Purchase of office supplies (pens, paper)",
                                        "-100000"
                                ),
                                new CreateTransactionRequest(
                                        "Refreshments for volunteer session",
                                        "-200000"
                                ),
                                new CreateTransactionRequest(
                                        "Rental fee for large seminar room",
                                        "-300000"
                                ),
                                new CreateTransactionRequest(
                                        "Social media ad boosting cost",
                                        "-100000"
                                ),
                                new CreateTransactionRequest(
                                        "Small props for team-building event",
                                        "-200000"
                                ),
                                new CreateTransactionRequest(
                                        "Transportation cost for executive board member",
                                        "-100000"
                                )
                        ),
                        List.of(
                                new CreateSampleVoteRequest(
                                        "Topic selection for next workshop",
                                        true,
                                        List.of(
                                                new SampleVoteOptionRequest(
                                                        "Topic A: Introduction to Spring Boot",
                                                        Collections.emptyList()
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Topic B: Advanced React Hooks",
                                                        Collections.emptyList()
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Topic C: Cloud Deployment Basics (AWS/Azure)",
                                                        Collections.emptyList()
                                                )
                                        )
                                ),
                                new CreateSampleVoteRequest(
                                        "Club Logo Design Final Vote",
                                        false,
                                        List.of(
                                                new SampleVoteOptionRequest(
                                                        "Design Alpha (Minimalist)",
                                                        Collections.emptyList()
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Design Beta (Modern Geometric)",
                                                        Collections.emptyList()
                                                )
                                        )
                                ),
                                new CreateSampleVoteRequest(
                                        "Weekly Meeting Time Preference",
                                        true,
                                        List.of(
                                                new SampleVoteOptionRequest(
                                                        "Monday Evening (19:00)",
                                                        Collections.emptyList()
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Wednesday Afternoon (14:00)",
                                                        Collections.emptyList()
                                                )
                                        )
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
                        ),
                        List.of(
                                new CreateTransactionRequest(
                                        "Fundraiser event profit sharing",
                                        "400000"
                                ),
                                new CreateTransactionRequest(
                                        "Sponsorship installment payment (Company B)",
                                        "200000"
                                ),
                                new CreateTransactionRequest(
                                        "Sale of old club inventory",
                                        "100000"
                                ),
                                new CreateTransactionRequest(
                                        "Payment for design services (logo update)",
                                        "-300000"
                                ),
                                new CreateTransactionRequest(
                                        "Purchase of small gifts for speakers",
                                        "-100000"
                                ),
                                new CreateTransactionRequest(
                                        "Monthly fee for cloud storage service",
                                        "-100000"
                                ),
                                new CreateTransactionRequest(
                                        "Repair of broken equipment",
                                        "-200000"
                                ),
                                new CreateTransactionRequest(
                                        "Transport reimbursement for club representatives",
                                        "-100000"
                                )
                        ),
                        List.of(
                                new CreateSampleVoteRequest(
                                        "Event Location Preference Poll",
                                        true,
                                        Arrays.asList(
                                                new SampleVoteOptionRequest(
                                                        "Location Alpha (University Hall)",
                                                        Collections.emptyList()
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Location Beta (Off-Campus Co-working Space)",
                                                        Collections.emptyList()
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Location Gamma (Outdoor Park Venue)",
                                                        Collections.emptyList()
                                                )
                                        )
                                ),
                                new CreateSampleVoteRequest(
                                        "Head of Outreach Committee Election",
                                        true,
                                        Arrays.asList(
                                                new SampleVoteOptionRequest(
                                                        "Candidate Emily",
                                                        Collections.emptyList()
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Candidate Michael",
                                                        Collections.emptyList()
                                                )
                                        )
                                ),
                                new CreateSampleVoteRequest(
                                        "Final Deadline Submission Date",
                                        false,
                                        Arrays.asList(
                                                new SampleVoteOptionRequest(
                                                        "Option 1: End of Month (30th)",
                                                        Collections.emptyList()
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Option 2: Middle of next month (15th)",
                                                        Collections.emptyList()
                                                )
                                        )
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
                        ),
                        List.of(
                                new CreateTransactionRequest(
                                        "Late membership fee collection (Group C)",
                                        "200000"
                                ),
                                new CreateTransactionRequest(
                                        "Donation for community outreach program",
                                        "300000"
                                ),
                                new CreateTransactionRequest(
                                        "Proceeds from lottery tickets",
                                        "100000"
                                ),
                                new CreateTransactionRequest(
                                        "Food and beverages for volunteer appreciation day",
                                        "-400000"
                                ),
                                new CreateTransactionRequest(
                                        "Maintenance service fee for club website",
                                        "-200000"
                                ),
                                new CreateTransactionRequest(
                                        "Purchase of first-aid kit and emergency supplies",
                                        "-100000"
                                ),
                                new CreateTransactionRequest(
                                        "Reimbursement for promotional poster printing",
                                        "-100000"
                                ),
                                new CreateTransactionRequest(
                                        "Taxi fare for guest speaker pickup",
                                        "-100000"
                                )
                        )
                )
        );
    }
}
