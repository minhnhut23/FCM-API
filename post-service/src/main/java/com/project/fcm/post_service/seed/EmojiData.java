package com.project.fcm.post_service.seed;

import com.project.fcm.post_service.models.Emoji;

import java.util.List;

public class EmojiData {

    public static List<Emoji> sampleEmoji() {
        return List.of(
                new Emoji(
                        "",
                        ""
                ),
                new Emoji (
                        "",
                        ""
                )
        );
    }
}
