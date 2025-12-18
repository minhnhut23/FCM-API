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
                private int orderIndex;
                private String question;
                private QuestionType type;
                private List<String> options;
                private boolean required;
        }

        @Data
        @AllArgsConstructor
        public static class SampleForm {
                private String title;
                private String description;
                private FormType type;
                private List<SampleQuestion> questions;
        }

        public static List<SampleForm> sampleForms() {
                return List.of(
                                new SampleForm(
                                                "Club Report Form",
                                                "Used to report the monthly or weekly status of the club.",
                                                FormType.CLUB_REPORT,
                                                List.of(
                                                                new SampleQuestion(1, "Club Name", QuestionType.TEXT,
                                                                                null, true),
                                                                new SampleQuestion(2, "Reporting Period (Month/Week)",
                                                                                QuestionType.TEXT, null, true),
                                                                new SampleQuestion(3, "Number of Activities Conducted",
                                                                                QuestionType.TEXT, null, true),
                                                                new SampleQuestion(4, "Number of Participants",
                                                                                QuestionType.TEXT, null, true),
                                                                new SampleQuestion(5, "Achievements / Highlights",
                                                                                QuestionType.TEXT, null, false),
                                                                new SampleQuestion(6, "Challenges / Issues Faced",
                                                                                QuestionType.TEXT, null, false),
                                                                new SampleQuestion(7, "Plans for Next Period",
                                                                                QuestionType.TEXT, null, false))),
                                new SampleForm(
                                                "Event Feedback Form",
                                                "Used to test the form-service system.",
                                                FormType.EVENT_FEEDBACK,
                                                List.of(
                                                                new SampleQuestion(1, "How would you rate the event?",
                                                                                QuestionType.MULTIPLE_CHOICE,
                                                                                List.of("Excellent", "Good", "Average",
                                                                                                "Poor"),
                                                                                true),
                                                                new SampleQuestion(2,
                                                                                "Which events would you like next?",
                                                                                QuestionType.CHECKBOX,
                                                                                List.of("Teambuilding", "Workshop",
                                                                                                "Talkshow"),
                                                                                false),
                                                                new SampleQuestion(3, "Additional feedback",
                                                                                QuestionType.TEXT, null, false))),
                                new SampleForm(
                                                "Club Feedback Form",
                                                "Used to collect opinions and evaluations about the club.",
                                                FormType.CLUB_FEEDBACK,
                                                List.of(
                                                                new SampleQuestion(1, "Rate the club from 1 to 5",
                                                                                QuestionType.MULTIPLE_CHOICE,
                                                                                List.of("1", "2", "3", "4", "5"), true),
                                                                new SampleQuestion(2,
                                                                                "How do you evaluate club activities?",
                                                                                QuestionType.MULTIPLE_CHOICE,
                                                                                List.of("Excellent", "Good", "Average",
                                                                                                "Poor"),
                                                                                true),
                                                                new SampleQuestion(3, "What should the club improve?",
                                                                                QuestionType.TEXT, null, false),
                                                                new SampleQuestion(4,
                                                                                "Do you want to join upcoming club activities?",
                                                                                QuestionType.MULTIPLE_CHOICE,
                                                                                List.of("Yes", "No"), true))),
                                new SampleForm(
                                                "Report Form",
                                                "Used to report posts, events, clubs, or users.",
                                                FormType.REPORT,
                                                List.of(
                                                                new SampleQuestion(1, "TargetId", QuestionType.TEXT,
                                                                                null, true),
                                                                new SampleQuestion(2, "Reason", QuestionType.TEXT, null,
                                                                                true))));
        }
}
