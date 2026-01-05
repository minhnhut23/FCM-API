package com.project.fcm.post_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmojiResponse {

    private UUID id;

    private String code;

    private String icon;

}
