package com.project.fcm.form_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorResponse {
    private String message;

    public String getMessage() {
        return message;
    }
}
