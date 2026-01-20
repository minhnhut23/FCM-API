package com.project.fcm.conversation_service.seed;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

public class MessageData {

    public static List<SampleConversation> sampleMessages() {
        return List.of(
                new SampleConversation(
                        "F-Coder",
                        List.of(
                            new SampleMessage(
                                    "clone.vyvy.101@gmail.com",
                                    "Xin chào mọi người đã đến với F-Coder nha"
                            ),
                                new SampleMessage(
                                        "clone.vyvy.3@gmail.com",
                                        "Chào nhen"
                                )
                        )
                ),
                new SampleConversation(
                        "F-Art",
                        List.of(
                                new SampleMessage(
                                        "clone.vyvy.1@gmail.com",
                                        "Hello"
                                ),
                                new SampleMessage(
                                        "clone.vyvy.6@gmail.com",
                                        "Hi~"
                                )
                        )
                ),
                new SampleConversation(
                        "F-JPC",
                        List.of(
                                new SampleMessage(
                                        "clone.vyvy.2@gmail.com",
                                        "WEI!"
                                ),
                                new SampleMessage(
                                        "clone.vyvy.12@gmail.com",
                                        "WEI!"
                                )
                        )
                )
        );

    }

    @Data
    @AllArgsConstructor
    public static class SampleConversation {
        private String name;
        private List<SampleMessage> messages;
    }


    @Data
    @AllArgsConstructor
    public static class SampleMessage {
        private String userEmail;
        private String message;
    }

}
