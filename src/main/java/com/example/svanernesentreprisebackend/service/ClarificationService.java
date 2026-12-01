package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.ClarificationAnswer;
import com.example.svanernesentreprisebackend.dto.ClarificationRequest;
import com.example.svanernesentreprisebackend.dto.ClarificationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClarificationService {

    @Autowired
    private GroqService groqService;

    public ClarificationResponse clarify(ClarificationRequest request) {

        if (request.getAnswers().size() >= 6) {
            return new ClarificationResponse(); // needsClarification = false
        }

        String text = "Kundens beskrivelse: " + request.getDescription() + "\n";
        for (ClarificationAnswer answer : request.getAnswers()) {
            text = text + "Spørgsmål: " + answer.getQuestion() + "\n";
            text = text + "Kundens svar: " + answer.getAnswer() + "\n";
        }

        return groqService.askAi(ClarificationPrompt.TEXT, text);
    }
}
