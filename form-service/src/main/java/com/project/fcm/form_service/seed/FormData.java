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
                        "Club Month Report Form",
                        "Used to report the monthly status of the club.",
                        FormType.CLUB_REPORT,
                        List.of(
                                new SampleQuestion(1, "1. Club Name", QuestionType.TEXT,
                                        null, true),
                                new SampleQuestion(2, "2. Reporting Period (Month)",
                                        QuestionType.NUMBER, null, true),
                                new SampleQuestion(3, "3. Did the club operate this month?",
                                        QuestionType.MULTIPLE_CHOICE, List.of(" Yes ", " No "), true),
                                new SampleQuestion(4, "4. Number of activities conducted",
                                        QuestionType.NUMBER, null, true),
                                new SampleQuestion(5, "5. Main activity types",
                                        QuestionType.CHECKBOX, List.of(" Workshop ", " Training ", " Competition ", " Social ", " Other"), false),
                                new SampleQuestion(6, "6. Main operating mode",
                                        QuestionType.MULTIPLE_CHOICE, List.of(" Online ", " Offline ", " Both"), false),
                                new SampleQuestion(7, "7. Average participants per activity",
                                        QuestionType.NUMBER, null, false),
                                new SampleQuestion(8, "8. Overall activity result", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" Good ", " Normal "," Poor "), true),
                                new SampleQuestion(9, "9. Total members", QuestionType.NUMBER,
                                        null, true),
                                new SampleQuestion(10, "10. Active members this period", QuestionType.NUMBER,
                                        null, true),
                                new SampleQuestion(11, "11. New members this month", QuestionType.NUMBER,
                                        null, true),
                                new SampleQuestion(12, "12. Members leaving this month", QuestionType.NUMBER,
                                        null, true),
                                new SampleQuestion(13, "13. Opening balance", QuestionType.NUMBER,
                                        null, true),
                                new SampleQuestion(14, "14.Total income", QuestionType.NUMBER,
                                        null, true),
                                new SampleQuestion(15, "15. Total expense", QuestionType.NUMBER,
                                        null, true),
                                new SampleQuestion(16, "16. Closing balance", QuestionType.NUMBER,
                                        null, true),
                                new SampleQuestion(17, "17. Any financial issue?", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" No "," Missing receipt "," Overspend "), true),
                                new SampleQuestion(18, "18. Did any problem occur?", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" No "," Yes "), true),
                                new SampleQuestion(19, "19. Problem type", QuestionType.CHECKBOX,
                                        List.of(" Human "," Budget "," Facility "," Other "), false),
                                new SampleQuestion(20, "20. Short problem description", QuestionType.TEXT,
                                        null, false),
                                new SampleQuestion(21, "21. Proposals to school", QuestionType.TEXT,
                                        null, false),
                                new SampleQuestion(22, "22. Activity effectiveness", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" 1 "," 2 "," 3 "," 4 "," 5 "), true),
                                new SampleQuestion(23, "23. Member engagement", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" 1 "," 2 "," 3 "," 4 "," 5 "), true),
                                new SampleQuestion(24, "24. Overall club status", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" Excellent "," Good "," Normal "," Weak "), true)
                        )),
                new SampleForm(
                        "Club Semester Report Form",
                        "Used to report the Semester status of the club.",
                        FormType.CLUB_REPORT,
                        List.of(
                                new SampleQuestion(1, "1. Club Name", QuestionType.TEXT,
                                        null, true),
                                new SampleQuestion(2, "2. Reporting Period (Semester)",
                                        QuestionType.TEXT, null, true),
                                new SampleQuestion(3, "3. Number of months reported",
                                        QuestionType.NUMBER, null, true),
                                new SampleQuestion(4, "4. Total activities in this term",
                                        QuestionType.NUMBER, null, true),
                                new SampleQuestion(5, "5. Average participants per activity",
                                        QuestionType.NUMBER, null, false),
                                new SampleQuestion(6, "6. Total income in this term",
                                        QuestionType.NUMBER, null, false),
                                new SampleQuestion(7, "7. Total expense in this term",
                                        QuestionType.NUMBER, null, false),
                                new SampleQuestion(8, "8. Number of financial issues", QuestionType.NUMBER,
                                        List.of(" Excellent ", "  Good ", "  Normal "," Weak "), true),
                                new SampleQuestion(9, "9. Overall performance this term", QuestionType.MULTIPLE_CHOICE,
                                        null, true),
                                new SampleQuestion(10, "10. Does the club meet operation requirements?", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" No "," Yes "), true),
                                new SampleQuestion(11, "11. Does the club follow school regulations?", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" No "," Yes "), true),
                                new SampleQuestion(12, "12. Is the club recommended to continue operating?", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" No "," Yes "), true),
                                new SampleQuestion(13, "13. Main achievements this term", QuestionType.TEXT,
                                        null, true),
                                new SampleQuestion(14, "14.Main contribution to students", QuestionType.TEXT,
                                        null, true),
                                new SampleQuestion(15, "15. Typical activity highlight", QuestionType.TEXT,
                                        null, true),
                                new SampleQuestion(16, "16. Financial stability", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" Stable "," Need attention "," Risky "), true),
                                new SampleQuestion(17, "17. Human resource stability", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" Stable "," Unstable "), true),
                                new SampleQuestion(18, "18. Major risks detected", QuestionType.TEXT,
                                        null, true),
                                new SampleQuestion(19, "19. Improvement plan for next term", QuestionType.TEXT,
                                        null, true),
                                new SampleQuestion(20, "20. Support request from school", QuestionType.TEXT,
                                        null, true),
                                new SampleQuestion(21, "21. Activity effectiveness", QuestionType.TEXT,
                                        null, false),
                                new SampleQuestion(22, "22. Member engagement", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" 1 "," 2 "," 3 "," 4 "," 5 "), true),
                                new SampleQuestion(23, "23. Overall club status", QuestionType.MULTIPLE_CHOICE,
                                        List.of(" 1 "," 2 "," 3 "," 4 "," 5 "), true),
                                new SampleQuestion(24, "24. Proposal for support", QuestionType.TEXT,
                                        null, true)
                        )),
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
