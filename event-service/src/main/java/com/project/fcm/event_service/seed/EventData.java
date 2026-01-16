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

        /* ================= ORGANIZER ================= */

        @Data
        @AllArgsConstructor
        public static class SampleOrganizer {
                private String clubName; // demo bằng name
                private OrganizerType type; // MAIN / CO_HOST
                private OrganizerStatus status; // JOINED / PENDING
        }

        /* ================= IMAGE ================= */

        @Data
        @AllArgsConstructor
        public static class SampleImage {
                private String url;
        }

        /* ================= EVENT ================= */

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
                private String location;
                private String plan;
                private String signatureUrl;
                private List<SampleOrganizer> organizers;
                private List<SampleImage> images;
        }

        /* ================= FACTORY ================= */

        private static SampleOrganizer mainOrganizer(String clubName) {
                return new SampleOrganizer(
                                clubName,
                                OrganizerType.MAIN,
                                OrganizerStatus.JOINED);
        }

        private static SampleOrganizer coHost(String clubName) {
                return new SampleOrganizer(
                                clubName,
                                OrganizerType.CO_HOST,
                                OrganizerStatus.JOINED);
        }

        private static SampleImage image(String url) {
                return new SampleImage(url);
        }

        /* ================= SEED DATA ================= */

        public static List<SampleEvent> sampleEvents() {
                return List.of(

                                new SampleEvent(
                                                "Hội Thảo Công Nghệ 2026",
                                                "Sự kiện chia sẻ kiến thức công nghệ",
                                                "AI, Cloud, Backend, Career Talk",
                                                LocalDate.now().plusDays(10),
                                                LocalDate.now().plusDays(10),
                                                LocalTime.of(8, 0),
                                                LocalTime.of(17, 0),
                                                EventStatus.ACTIVE,
                                                null,
                                                "Hội trường B1",
                                                """
                                                                08:00 - Check-in
                                                                09:00 - Khai mạc
                                                                10:00 - AI Talk
                                                                13:30 - Workshop Backend
                                                                16:30 - Bế mạc
                                                                """,
                                                DEFAULT_SIGNATURE_URL,
                                                List.of(
                                                                mainOrganizer("CLB Công Nghệ"),
                                                                coHost("CLB Truyền Thông")),
                                                List.of(
                                                                image(DEFAULT_SIGNATURE_URL),
                                                                image("https://backstage.vn/storage/2020/06/Screenshot-8.png"))),

                                new SampleEvent(
                                                "Ngày Hội Thể Thao Sinh Viên",
                                                "Sự kiện thể thao thường niên",
                                                "Bóng đá, cầu lông, chạy bộ",
                                                LocalDate.now().plusDays(20),
                                                LocalDate.now().plusDays(20),
                                                LocalTime.of(7, 0),
                                                LocalTime.of(18, 0),
                                                EventStatus.ACTIVE,
                                                null,
                                                "Sân vận động trường",
                                                "Thi đấu – giao lưu – trao giải",
                                                DEFAULT_SIGNATURE_URL,
                                                List.of(
                                                                mainOrganizer("CLB Thể Thao")),
                                                List.of(
                                                                image("https://cdn-images.vtv.vn/thumb_w/730/66349b6076cb4dee98746cf1/2025/06/21/package-media.png"))));
        }
}
