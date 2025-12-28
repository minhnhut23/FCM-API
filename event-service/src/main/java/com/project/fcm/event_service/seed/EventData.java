package com.project.fcm.event_service.seed;

import com.project.fcm.event_service.models.enums.EventStatus;
import com.project.fcm.event_service.models.enums.OrganizerStatus;
import com.project.fcm.event_service.models.enums.OrganizerType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class EventData {

        private static final String DEFAULT_SIGNATURE_URL = "https://img.tripi.vn/cdn-cgi/image/width=700,height=700/https://gcs.tripi.vn/public-tripi/tripi-feed/img/482751wUJ/anh-mo-ta.png";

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
                private UUID createdBy;
                private String clubName;
                private String location;
                private String plan;
                private String signatureUrl;
                private List<SampleOrganizer> organizers;
                private List<SampleImage> images;
        }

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
                                                EventStatus.ACTIVE,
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
                                                EventStatus.ACTIVE,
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
                                                "Hội Thảo Công nghệ 2026",
                                                "Sự kiện chia sẻ kiến thức về công nghệ mới.",
                                                "Nội dung bao gồm AI, Cloud và Microservices.",
                                                LocalDate.now().plusDays(7),
                                                LocalDate.now().plusDays(7),
                                                LocalTime.of(8, 0),
                                                LocalTime.of(12, 0),
                                                EventStatus.ACTIVE,
                                                null,
                                                "F-Art",
                                                "Hội trường B1",
                                                "Plan chi tiết cho sự kiện 2026",
                                                DEFAULT_SIGNATURE_URL,
                                                List.of(mainOrganizer(UUID.randomUUID())),
                                                List.of(
                                                                sampleImage("https://img.tripi.vn/cdn-cgi/image/width=700,height=700/https://gcs.tripi.vn/public-tripi/tripi-feed/img/482751wUJ/anh-mo-ta.png"),
                                                                sampleImage("https://vcdn1-vnexpress.vnecdn.net/2022/02/09/jack-6190-1627551850-6785-1644377647.jpg?w=680&h=0&q=100&dpr=2&fit=crop&s=QoohbC9-4-TDydSobG7wew"))));
        }
}
