package com.project.fcm.event_service.seed;

import com.project.fcm.event_service.models.enums.EventStatus;
import com.project.fcm.event_service.models.enums.EventType;
import com.project.fcm.event_service.models.enums.OrganizerStatus;
import com.project.fcm.event_service.models.enums.OrganizerType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class EventData {

        private static final String DEFAULT_SIGNATURE_URL = "https://img.tripi.vn/cdn-cgi/image/width=700,height=700/https://gcs.tripi.vn/public-tripi/tripi-feed/img/482751wUJ/anh-mo-ta.png";

        private static SampleOrganizer mainOrganizer(UUID clubId) {
                return new SampleOrganizer(clubId, OrganizerType.MAIN, OrganizerStatus.JOINED);
        }

        private static SampleImage sampleImage(String url) {
                return new SampleImage(url);
        }

        public static List<SampleEvent> sampleEvents() {
                return List.of(
                                new SampleEvent(
                                                "Hội Thảo Công nghệ 2025",
                                                "Sự kiện chia sẻ kiến thức về công nghệ mới.",
                                                "Nội dung bao gồm AI, Cloud và Microservices.",
                                                LocalDate.now().plusDays(7),
                                                LocalDate.now().plusDays(7),
                                                LocalTime.of(8, 0),
                                                LocalTime.of(12, 0),
                                                EventStatus.UPCOMING,
                                                null,
                                                "Hội trường A1",
                                                "Plan chi tiết cho sự kiện 2025",
                                                DEFAULT_SIGNATURE_URL,
                                                List.of(mainOrganizer(UUID.randomUUID())),
                                                List.of(
                                                                sampleImage("https://img.tripi.vn/cdn-cgi/image/width=700,height=700/https://gcs.tripi.vn/public-tripi/tripi-feed/img/482751wUJ/anh-mo-ta.png"),
                                                                sampleImage("https://vcdn1-vnexpress.vnecdn.net/2022/02/09/jack-6190-1627551850-6785-1644377647.jpg?w=680&h=0&q=100&dpr=2&fit=crop&s=QoohbC9-4-TDydSobG7wew"))),
                                new SampleEvent(
                                                "Ngày Hội Thể Thao Sinh Viên",
                                                "Sự kiện thể thao thường niên dành cho sinh viên.",
                                                "Bao gồm bóng đá, cầu lông, chạy bộ.",
                                                LocalDate.now().plusDays(14),
                                                LocalDate.now().plusDays(14),
                                                LocalTime.of(7, 0),
                                                LocalTime.of(18, 0),
                                                EventStatus.UPCOMING,
                                                null,
                                                "Sân vận động trường",
                                                "Plan chi tiết cho ngày hội thể thao",
                                                DEFAULT_SIGNATURE_URL,
                                                List.of(mainOrganizer(UUID.randomUUID())),
                                                List.of(
                                                                sampleImage("https://backstage.vn/storage/2020/06/Screenshot-8.png"),
                                                                sampleImage("https://cdn-images.vtv.vn/thumb_w/730/66349b6076cb4dee98746cf1/2025/06/21/package-media-69682715409995507978890-00485065926931901611594.png"))));
        }

        public static List<SampleEventWithClub> sampleEventsWithClub() {
                return List.of(
                                new SampleEventWithClub(
                                                "Art workshop",
                                                "A hands-on workshop for students to explore basic art and creative techniques.",
                                                "Introduction, guided practice, artwork sharing.",
                                                LocalDate.now().plusDays(7),
                                                LocalDate.now().plusDays(7),
                                                LocalTime.of(8, 0),
                                                LocalTime.of(12, 0),
                                                EventStatus.PENDING,
                                                "clone.vyvy.1@gmail.com",
                                                "F-Art",
                                                "School, Room G211",
                                                "1 instructor, 2 organizers; art materials and workspace.",
                                                DEFAULT_SIGNATURE_URL,
                                                Collections.emptyList(),
                                                List.of(
                                                                sampleImage("https://media.istockphoto.com/id/1594228594/photo/close-up-image-of-a-young-creative-artists-hands-smeared-with-watercolors-holding-a-spatula.jpg?s=612x612&w=0&k=20&c=G-bXSkCLcgiaEkmD-GGe48TsrF0l6X2ebg-zAjtEFcA="),
                                                                sampleImage("https://t4.ftcdn.net/jpg/03/34/37/07/360_F_334370785_9h2b0jEwLY84FzgXDOPcfXgaq0shiBHi.jpg")),
                                                000000.00,
                                                EventType.CLUB_EVENT,
                                                Collections.emptyList()),
                                new SampleEventWithClub(
                                                "Web Design Basics Workshop",
                                                "A beginner workshop introducing basic web design and UI/UX concepts.",
                                                "Web design overview, UI/UX principles, simple practice, Q&A.",
                                                LocalDate.now().plusDays(7),
                                                LocalDate.now().plusDays(7),
                                                LocalTime.of(8, 0),
                                                LocalTime.of(12, 0),
                                                EventStatus.PENDING,
                                                "clone.vyvy.101@gmail.com",
                                                "F-Coder",
                                                "School, Room G306",
                                                "2 speaker; projector and learning materials.",
                                                DEFAULT_SIGNATURE_URL,
                                                Collections.emptyList(),
                                                List.of(
                                                                sampleImage("https://i.ytimg.com/vi/B-ytMSuwbf8/maxresdefault.jpg"),
                                                                sampleImage("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRkWAONVconouI09uhQ3FEhrvnTQaO7e0CBNQ&s")),
                                                000000.00,
                                                EventType.CLUB_EVENT,
                                                Collections.emptyList()),
                                new SampleEventWithClub(
                                                "Cosplay Day",
                                                "A cosplay event for students to showcase creativity.",
                                                "Cosplay showcase, mini contest",
                                                LocalDate.now().plusDays(7),
                                                LocalDate.now().plusDays(7),
                                                LocalTime.of(8, 0),
                                                LocalTime.of(12, 0),
                                                EventStatus.UPCOMING,
                                                "clone.vyvy.2@gmail.com",
                                                "F-JPC",
                                                "School, Room G01",
                                                "organizers, sound system, stage setup, prizes.",
                                                DEFAULT_SIGNATURE_URL,
                                                Collections.emptyList(),
                                                List.of(
                                                                sampleImage("https://img.freepik.com/premium-psd/cosplay-day-text-effect_23-2151623771.jpg?w=360"),
                                                                sampleImage("https://www.shutterstock.com/image-vector/cosplay-comic-book-style-word-260nw-1109798882.jpg")),
                                                000000.00,
                                                EventType.CLUB_EVENT,
                                                List.of(
                                                                "clone.vyvy.101@gmail.com",
                                                                "clone.vyvy.3@gmail.com",
                                                                "clone.vyvy.103@gmail.com",
                                                                "clone.vyvy.9@gmail.com",
                                                                "clone.vyvy.111@gmail.com",
                                                                "clone.vyvy.108@gmail.com")));
        }

        @Data
        @AllArgsConstructor
        public static class SampleOrganizer {
                private UUID clubId;
                private OrganizerType type;
                private OrganizerStatus status;
        }

        @Data
        @AllArgsConstructor
        public static class SampleImage {
                private String url;
        }

        @Data
        @AllArgsConstructor
        public static class SampleEvent {
                private String name;
                private String introduction;
                private String content;
                private LocalDate startDate;
                private LocalDate endDate;
                private LocalTime startTime;
                private LocalTime endTime;
                private EventStatus status;
                private UUID createdBy;
                private String location; // chỉ text
                private String plan;
                private String signatureUrl;
                private List<SampleOrganizer> organizers;
                private List<SampleImage> images;
        }

        @Data
        @AllArgsConstructor
        public static class SampleEventWithClub {
                private String name;
                private String introduction;
                private String content;
                private LocalDate startDate;
                private LocalDate endDate;
                private LocalTime startTime;
                private LocalTime endTime;
                private EventStatus status;
                private String createdBy;
                private String clubName;
                private String location;
                private String plan;
                private String signatureUrl;
                private List<SampleOrganizer> organizers;
                private List<SampleImage> images;
                private Double budget;
                private EventType eventType;
                private List<String> userJoinEmail;
        }
}
