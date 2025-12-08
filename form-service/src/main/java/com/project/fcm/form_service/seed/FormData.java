package com.project.fcm.form_service.seed;

import com.project.fcm.form_service.models.enums.QuestionType;
import com.project.fcm.form_service.models.enums.FormType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

public class FormData {

        @Data
        @AllArgsConstructor
        public static class SampleQuestion {
                private int orderIndex; // đặt lên đầu
                private String question;
                private QuestionType type;
                private List<String> options;
        }

        @Data
        @AllArgsConstructor
        public static class SampleForm {
                private String title;
                private String description;
                private FormType type; // <-- set type luôn
                private List<SampleQuestion> questions;
        }

        public static List<SampleForm> sampleForms() {
                return List.of(
                                // Mẫu đăng ký CLB
                                new SampleForm(
                                                "Đơn đăng ký tham gia CLB",
                                                "Form dành cho admin tạo dùng thử.",
                                                FormType.REQUEST,
                                                List.of(
                                                                new SampleQuestion(1, "Họ và tên", QuestionType.TEXT,
                                                                                null),
                                                                new SampleQuestion(2, "Giới tính",
                                                                                QuestionType.MULTIPLE_CHOICE,
                                                                                List.of("Nam", "Nữ", "Khác")),
                                                                new SampleQuestion(3, "Sở thích", QuestionType.CHECKBOX,
                                                                                List.of("Code", "Vẽ", "Nhạc", "Khác")),
                                                                new SampleQuestion(4, "Ngày sinh", QuestionType.DATE,
                                                                                null),
                                                                new SampleQuestion(5, "Điểm mạnh của bạn",
                                                                                QuestionType.TEXT, null))),

                                // Mẫu feedback sự kiện
                                new SampleForm(
                                                "Phiếu khảo sát sự kiện",
                                                "Dùng để test hệ thống form-service.",
                                                FormType.EVENT_FEEDBACK,
                                                List.of(
                                                                new SampleQuestion(1, "Bạn đánh giá sự kiện thế nào?",
                                                                                QuestionType.MULTIPLE_CHOICE,
                                                                                List.of("Tốt", "Ổn", "Kém")),
                                                                new SampleQuestion(2, "Bạn muốn sự kiện nào tiếp theo?",
                                                                                QuestionType.CHECKBOX,
                                                                                List.of("Teambuilding", "Workshop",
                                                                                                "Talkshow")),
                                                                new SampleQuestion(3, "Góp ý khác", QuestionType.TEXT,
                                                                                null))),

                                // Mẫu feedback CLB
                                new SampleForm(
                                                "Phiếu khảo sát CLB",
                                                "Dùng để thu thập ý kiến và đánh giá CLB.",
                                                FormType.CLUB_FEEDBACK,
                                                List.of(
                                                                new SampleQuestion(1, "Cho điểm CLB từ 1 đến 5",
                                                                                QuestionType.MULTIPLE_CHOICE,
                                                                                List.of("1", "2", "3", "4", "5")),
                                                                new SampleQuestion(2,
                                                                                "Bạn đánh giá hoạt động CLB thế nào?",
                                                                                QuestionType.MULTIPLE_CHOICE,
                                                                                List.of("Rất tốt", "Tốt", "Trung bình",
                                                                                                "Kém")),
                                                                new SampleQuestion(3, "Bạn muốn CLB cải thiện gì?",
                                                                                QuestionType.TEXT, null),
                                                                new SampleQuestion(4,
                                                                                "Bạn có muốn tham gia các hoạt động CLB tiếp theo?",
                                                                                QuestionType.MULTIPLE_CHOICE,
                                                                                List.of("Có", "Không")))),
                                new SampleForm(
                                                "Form Report",
                                                "Dùng để báo cáo bài viết, sự kiện, CLB hoặc người dùng.",
                                                FormType.REPORT,
                                                List.of(
                                                                new SampleQuestion(1, "TargetId", QuestionType.TEXT,
                                                                                null),
                                                                new SampleQuestion(2, "Reason", QuestionType.TEXT,
                                                                                null))));
        }
}
