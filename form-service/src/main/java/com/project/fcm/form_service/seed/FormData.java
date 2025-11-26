package com.project.fcm.form_service.seed;

import java.util.List;

import com.project.fcm.form_service.models.enums.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Data;

public class FormData {

    @Data
    @AllArgsConstructor
    public static class SampleQuestion {
        private String question;
        private QuestionType type;
        private List<String> options;
        private int orderIndex;
    }

    @Data
    @AllArgsConstructor
    public static class SampleForm {
        private String title;
        private String description;
        private List<SampleQuestion> questions;
    }

    public static List<SampleForm> sampleForms() {
        return List.of(

                new SampleForm(
                        "Đơn đăng ký tham gia CLB",
                        "Form dành cho admin tạo dùng thử.",
                        List.of(
                                new SampleQuestion("Họ và tên", QuestionType.TEXT, null, 1),
                                new SampleQuestion("Giới tính", QuestionType.MULTIPLE_CHOICE,
                                        List.of("Nam", "Nữ", "Khác"), 2),
                                new SampleQuestion("Sở thích", QuestionType.CHECKBOX,
                                        List.of("Code", "Vẽ", "Nhạc", "Khác"), 3),
                                new SampleQuestion("Ngày sinh", QuestionType.DATE, null, 4),
                                new SampleQuestion("Điểm mạnh của bạn", QuestionType.TEXT, null, 5))),

                new SampleForm(
                        "Phiếu khảo sát sự kiện",
                        "Dùng để test hệ thống form-service.",
                        List.of(
                                new SampleQuestion("Bạn đánh giá sự kiện thế nào?", QuestionType.TEXT, null, 1),
                                new SampleQuestion("Mức độ hài lòng", QuestionType.MULTIPLE_CHOICE,
                                        List.of("Tốt", "Ổn", "Kém"), 2),
                                new SampleQuestion("Bạn muốn sự kiện nào tiếp theo?", QuestionType.CHECKBOX,
                                        List.of("Teambuilding", "Workshop", "Talkshow"), 3),
                                new SampleQuestion("Ngày tham gia", QuestionType.DATE, null, 4),
                                new SampleQuestion("Góp ý khác", QuestionType.TEXT, null, 5))));
    }
}
