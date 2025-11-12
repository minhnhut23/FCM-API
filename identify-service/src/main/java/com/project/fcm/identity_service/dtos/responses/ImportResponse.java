package com.project.fcm.identity_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImportResponse {
    private int createdCount;
    private List<String> success;
    private List<String> skipped;
    private List<String> errors;
}
