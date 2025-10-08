package com.project.fcm.post_service.configs;

import com.project.fcm.post_service.models.Emoji;
import com.project.fcm.post_service.repositories.EmojiRepository;
import com.project.fcm.post_service.seed.EmojiData;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@AllArgsConstructor
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(EmojiRepository emojiRepository) {
        return args -> {

//            EmojiData.sampleEmoji().forEach(req -> {
//                if(emojiRepository.existsByCodeOrIconIgnoreCase(req.getCode(), req.getIcon())) {
//                    System.out.println("Emoji: " + req.getCode() + " already exists, skipping.");
//                } else {
//                    Emoji emoji = new Emoji();
//                    emoji.setCode(req.getCode());
//                    emoji.setIcon(req.getIcon());
//
//                    emojiRepository.save(emoji);
//
//                    System.out.println("Create emoji: " + emoji.getCode() + " successfully!");
//                }
//            });
//
//            System.out.println("✔ Sample emojis initialized.");

        };
    }
}
