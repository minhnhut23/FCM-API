package com.project.fcm.club_service.seed;

import com.project.fcm.club_service.dtos.requests.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ClubData {

    public static List<CreateClubSampleRequest> sampleClubs() {
        return List.of(
                new CreateClubSampleRequest(
                        "F-Coder",
                        "F-Coder: Where Ideas Become Code and Passion Begins!\n" +
                                "Do you have a burning passion for technology? Do you enjoy solving problems with logic " +
                                "and dream of turning ideas into lines of code that “speak”?\n" +
                                "Welcome to F-Coder – a community for future innovators!\n" +
                                "We believe that:\n" +
                                "Creativity Starts with Logic: From numbers and algorithms, we bring ideas and products to life.\n" +
                                "Continuous Learning: From those very first clumsy lines of code, we grow together and face every technological challenge as a team.\n" +
                                "F-Coder is a place filled with companions who will support you through every bug and every deadline.\n" +
                                "Do not worry if you lack experience! Just bring your passion, and we will help you nurture it into a beacon of technological growth.\n" +
                                "Join F-Coder to begin your programming journey and turn your potential into reality!",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1765446288/z7316140920499_9197d36589d78634cb4e1dbdc2aa6d3f_nhzxbc.jpg",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1765446584/meme-chay-deadline-vua-thuc-te-vua-hai-huoc-nen-de-lan-toa-rong-rai_w6qs6p.jpg",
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
                                                        // Bầu chọn: Đạt, Hân, Minh
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Trần Thành Đạt"),
                                                                new SampleVoteAnswerRequest("Lê Ngọc Hân"),
                                                                new SampleVoteAnswerRequest("Hoàng Gia Minh")
                                                        )
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Topic B: Advanced React Hooks",
                                                        // Bầu chọn: An, Vy
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Lê Phúc An"),
                                                                new SampleVoteAnswerRequest("Võ Tường Vy")
                                                        )
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Topic C: Cloud Deployment Basics (AWS/Azure)",
                                                        // Bầu chọn: Linh, Công, Khánh
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Phạm Ngọc Thảo Linh"),
                                                                new SampleVoteAnswerRequest("Võ Thành Công"),
                                                                new SampleVoteAnswerRequest("Diệp Huy Khánh")
                                                        )
                                                )
                                        )
                                ),
                                new CreateSampleVoteRequest(
                                        "Club Logo Design Final Vote",
                                        false, // inactive
                                        List.of(
                                                new SampleVoteOptionRequest(
                                                        "Design Alpha (Minimalist)",
                                                        // Bầu chọn: Đạt, Hân, An, Công
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Trần Thành Đạt"),
                                                                new SampleVoteAnswerRequest("Lê Ngọc Hân"),
                                                                new SampleVoteAnswerRequest("Lê Phúc An"),
                                                                new SampleVoteAnswerRequest("Võ Thành Công")
                                                        )
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Design Beta (Modern Geometric)",
                                                        // Bầu chọn: Minh, Vy, Linh, Khánh
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Hoàng Gia Minh"),
                                                                new SampleVoteAnswerRequest("Võ Tường Vy"),
                                                                new SampleVoteAnswerRequest("Phạm Ngọc Thảo Linh"),
                                                                new SampleVoteAnswerRequest("Diệp Huy Khánh")
                                                        )
                                                )
                                        )
                                ),
                                new CreateSampleVoteRequest(
                                        "Weekly Meeting Time Preference",
                                        true,
                                        List.of(
                                                new SampleVoteOptionRequest(
                                                        "Monday Evening (19:00)",
                                                        // Bầu chọn: Đạt, Hân, Minh, Linh, Khánh
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Trần Thành Đạt"),
                                                                new SampleVoteAnswerRequest("Lê Ngọc Hân"),
                                                                new SampleVoteAnswerRequest("Hoàng Gia Minh"),
                                                                new SampleVoteAnswerRequest("Phạm Ngọc Thảo Linh"),
                                                                new SampleVoteAnswerRequest("Diệp Huy Khánh")
                                                        )
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Wednesday Afternoon (14:00)",
                                                        // Bầu chọn: An, Vy, Công
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Lê Phúc An"),
                                                                new SampleVoteAnswerRequest("Võ Tường Vy"),
                                                                new SampleVoteAnswerRequest("Võ Thành Công")
                                                        )
                                                )
                                        )
                                )
                        )
                ),
                new CreateClubSampleRequest(
                        "F-Art",
                        "F-Art – Where the Heart Speaks and Colors Lead the Way\n>" +
                                "Do you long to immerse yourself in colors, free-flowing strokes, and the limitless creation of artistic works?\n" +
                                "At F-Art, we believe in one simple truth: “Anyone can be an artist, as long as they dare to express themselves.”\n" +
                                "Who are we?\n" +
                                "F-Art is an art club where you can turn any spark of inspiration into reality.\n" +
                                "From focused workshops and collaborative design projects to moments when your own creations light up the stage — " +
                                "F-Art is where art becomes a voice from the heart, not just drawings or designs.\n" +
                                "Every member of F-Art is a unique shade, blending together to paint a vibrant collective masterpiece.\n" +
                                "We value every style, every idea, and encourage you to break free from all boundaries.\n" +
                                "Because life is more beautiful when it is full of color.\n" +
                                "Let art guide you and bring more color into your world.",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1765446721/images_rwlpyu.jpg",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1765446672/images_afdzlr.jpg",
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
                                        List.of(
                                                new SampleVoteOptionRequest(
                                                        "Location Alpha (University Hall)",
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Dương Ánh Tuyết"),
                                                                new SampleVoteAnswerRequest("Đặng Gia Bảo"),
                                                                new SampleVoteAnswerRequest("Đỗ Đoàn Yên Nhi")
                                                        )
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Location Beta (Off-Campus Co-working Space)",
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Nguyễn Thúy Hằng"),
                                                                new SampleVoteAnswerRequest("Triệu Minh Quang"),
                                                                new SampleVoteAnswerRequest("Dương Hùng Anh")
                                                        )
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Location Gamma (Outdoor Park Venue)",
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Hồ Khánh Bằng"),
                                                                new SampleVoteAnswerRequest("Phạm Bảo Nam")
                                                        )
                                                )
                                        )
                                ),

                                new CreateSampleVoteRequest(
                                        "Head of Outreach Committee Election",
                                        true,
                                        List.of(
                                                new SampleVoteOptionRequest(
                                                        "Candidate Emily",
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Dương Ánh Tuyết"),
                                                                new SampleVoteAnswerRequest("Đặng Gia Bảo"),
                                                                new SampleVoteAnswerRequest("Đỗ Đoàn Yên Nhi"),
                                                                new SampleVoteAnswerRequest("Nguyễn Thúy Hằng")
                                                        )
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Candidate Michael",
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Triệu Minh Quang"),
                                                                new SampleVoteAnswerRequest("Dương Hùng Anh"),
                                                                new SampleVoteAnswerRequest("Hồ Khánh Bằng"),
                                                                new SampleVoteAnswerRequest("Phạm Bảo Nam")
                                                        )
                                                )
                                        )

                                ),

                                new CreateSampleVoteRequest(
                                        "Final Deadline Submission Date",
                                        false,
                                        List.of(
                                                new SampleVoteOptionRequest(
                                                        "Option 1: End of Month (30th)",
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Dương Ánh Tuyết"),
                                                                new SampleVoteAnswerRequest("Đặng Gia Bảo"),
                                                                new SampleVoteAnswerRequest("Đỗ Đoàn Yên Nhi"),
                                                                new SampleVoteAnswerRequest("Nguyễn Thúy Hằng"),
                                                                new SampleVoteAnswerRequest("Triệu Minh Quang")
                                                        )
                                                ),
                                                new SampleVoteOptionRequest(
                                                        "Option 2: Middle of next month (15th)",
                                                        List.of(
                                                                new SampleVoteAnswerRequest("Dương Hùng Anh"),
                                                                new SampleVoteAnswerRequest("Hồ Khánh Bằng"),
                                                                new SampleVoteAnswerRequest("Phạm Bảo Nam")
                                                        )
                                                )
                                        )
                                )
                        )
                ),  new CreateClubSampleRequest(
                        "F-JPC",
                        "F-JPC: Connect Your Passion – Explore Japan from Every Angle\n" +
                                "Do you have a deep fascination for the Land of the Rising Sun? Are you eager to master Japanese " +
                                "and discover the unique blend of traditional culture and modern pop culture (Anime, Manga, J-Pop)?\n" +
                                "F-JPC is the place for young individuals who want to grow holistically—where knowledge " +
                                "and enjoyment go hand in hand.\n" +
                                "At F-JPC, we offer:\n" +
                                "Practical Language Learning: Introductory Japanese sessions that help you build " +
                                "a solid communication foundation in a fun and engaging way.\n" +
                                "Vibrant Culture Exchange: Dynamic discussions about the worlds of " +
                                "Anime, Manga, and the latest entertainment trends.\n" +
                                "Hands-on Experiences: Turn your interests into real projects while strengthening " +
                                "your organizational and teamwork skills.\n" +
                                "If you’re looking for a space to learn, connect, and ignite your passion for Japan, F-JPC is your destination!\n" +
                                "Follow us to stay updated on our upcoming exciting activities!",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1765446228/z7316140906426_b9018e685d99421e3f9a659cecd3dcfb_x6xud2.jpg",
                        "https://res.cloudinary.com/dy2bmaqxa/image/upload/v1765446338/infinity-nikki-collage-of-momo-in-his-many-cloaks_zczj0q.jpg",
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
