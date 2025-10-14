package com.project.fcm.post_service.seed;

import com.project.fcm.post_service.models.Emoji;

import java.util.List;

public class EmojiData {

    public static List<Emoji> sampleEmoji() {
        return List.of(
                new Emoji(
                        "LIKE",
                        "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Hand%20gestures/Thumbs%20Up.png"
                ),
                new Emoji (
                        "HEART",
                        "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Growing%20Heart.png"
                ),
                new Emoji (
                        "SMILE",
                        "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Slightly%20Smiling%20Face.png"
                ),
                new Emoji(
                        "HAHA",
                        "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Face%20with%20Tears%20of%20Joy.png"
                ),
                new Emoji(
                        "WOW",
                        "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Face%20with%20Open%20Mouth.png"
                ),
                new Emoji (
                        "SAD",
                        "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Crying%20Face.png"
                ),
                new Emoji(
                        "ANGRY",
                        "https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Smilies/Angry%20Face.png"
                )
        );
    }
}
