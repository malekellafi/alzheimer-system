package com.alzheimer.patientservice.controller;

import com.alzheimer.patientservice.dto.ChatbotAskRequestDTO;
import com.alzheimer.patientservice.dto.ChatbotAskResponseDTO;
import com.alzheimer.patientservice.dto.ChatbotQuestionDTO;
import com.alzheimer.patientservice.service.ILivreurChatbotService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/livreur-chatbot")
@AllArgsConstructor
public class LivreurChatbotController {

    private final ILivreurChatbotService chatbotService;

    @GetMapping("/questions")
    public List<ChatbotQuestionDTO> getQuestions() {
        return chatbotService.getPredefinedQuestions();
    }

    @PostMapping("/ask")
    public ChatbotAskResponseDTO ask(@RequestBody ChatbotAskRequestDTO request) {
        return chatbotService.askPredefinedQuestion(request);
    }
}
