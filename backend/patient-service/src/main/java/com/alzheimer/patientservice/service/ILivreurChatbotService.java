package com.alzheimer.patientservice.service;

import com.alzheimer.patientservice.dto.ChatbotAskRequestDTO;
import com.alzheimer.patientservice.dto.ChatbotAskResponseDTO;
import com.alzheimer.patientservice.dto.ChatbotQuestionDTO;

import java.util.List;

public interface ILivreurChatbotService {
    List<ChatbotQuestionDTO> getPredefinedQuestions();

    ChatbotAskResponseDTO askPredefinedQuestion(ChatbotAskRequestDTO request);
}
