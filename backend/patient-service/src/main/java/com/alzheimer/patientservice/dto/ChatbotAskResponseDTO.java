package com.alzheimer.patientservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatbotAskResponseDTO {
    private String questionKey;
    private String questionLabel;
    private String answer;
    private LocalDateTime generatedAt;
}
