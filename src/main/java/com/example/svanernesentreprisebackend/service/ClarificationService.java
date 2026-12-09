package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.ClarificationRequest;
import com.example.svanernesentreprisebackend.dto.ClarificationResponse;
import com.example.svanernesentreprisebackend.dto.QuestionAnswer;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClarificationService {

    public static final int MAX_ANSWERS = 6;

    // Opgaver firmaet ikke udfører (tømrer, murer, maler, el og VVS er det eneste vi laver)
    private static final List<String> OUT_OF_SCOPE_WORDS = List.of(
            "tag", "taget", "tagrende", "tagrender", "tagsten", "tagpap",
            "haven", "havearbejde", "hæk", "hækken", "græs", "græsplæne", "fælde", "fældning",
            "flytning", "flyttefirma", "rengøring", "vinduespudsning",
            "bil", "bilen", "computer", "pc");

    // El og VVS kræver altid besigtigelse, så der skal ikke spørges ind til størrelse
    private static final List<String> EL_VVS_WORDS = List.of(
            "el", "stikkontakt", "stikkontakter", "lampe", "lamper", "elinstallation",
            "vvs", "toilet", "håndvask", "rør", "radiator", "vandhane");

    public static final String QUESTION_MORE_TEXT = "Kan du beskrive lidt mere, hvad der skal laves?";
    public static final String QUESTION_SIZE = "Hvor stort er området i m²?";
    public static final String QUESTION_WALLS = "Er væggene i god stand, eller skal de spartles eller slibes først?";
    public static final String QUESTION_OLD_FLOOR = "Skal det gamle gulv fjernes først?";

    public static final String OUT_OF_SCOPE_MESSAGE = "Vi udfører desværre ikke den type opgave. "
            + "Er du i tvivl, er du velkommen til at skrive til os via kontaktformularen.";

    public ClarificationResponse clarify(ClarificationRequest request) {

        ClarificationResponse response = new ClarificationResponse(); // needsClarification = false

        // Saml kundens beskrivelse og svar til én tekst, som vi kan søge i
        String text = request.getDescription().toLowerCase();
        for (QuestionAnswer answer : request.getAnswers()) {
            if (answer.getAnswer() != null) {
                text = text + " " + answer.getAnswer().toLowerCase();
            }
        }

        // Udfører firmaet ikke opgaven, afviser vi venligt og henviser til kontaktformularen
        if (containsWord(text, OUT_OF_SCOPE_WORDS)) {
            response.setOutOfScope(true);
            response.setMessage(OUT_OF_SCOPE_MESSAGE);
            return response;
        }

        // Har kunden svaret på mange spørgsmål, stopper vi med at spørge
        if (request.getAnswers().size() >= MAX_ANSWERS) {
            return response;
        }

        // El og VVS skal altid besigtiges, så vi spørger ikke ind
        if (containsWord(text, EL_VVS_WORDS)) {
            return response;
        }

        // Meget kort beskrivelse uden svar: bed om mere
        if (request.getDescription().trim().split(" ").length < 4) {
            askIfNotAsked(response, request, QUESTION_MORE_TEXT);
        }

        // Ingen tal i teksten betyder ingen størrelse
        if (!containsNumber(text)) {
            askIfNotAsked(response, request, QUESTION_SIZE);
        }

        // Maling: vi skal vide om væggene skal spartles først
        if (text.contains("mal") && !text.contains("spartl") && !text.contains("slib")
                && !text.contains("god stand") && !text.contains("fine")) {
            askIfNotAsked(response, request, QUESTION_WALLS);
        }

        // Nyt gulv: vi skal vide om det gamle gulv skal fjernes
        if (text.contains("gulv") && !text.contains("fjern")) {
            askIfNotAsked(response, request, QUESTION_OLD_FLOOR);
        }

        response.setNeedsClarification(!response.getQuestions().isEmpty());
        return response;
    }

    // Spørg kun, hvis kunden ikke allerede har fået spørgsmålet
    private void askIfNotAsked(ClarificationResponse response, ClarificationRequest request, String question) {
        for (QuestionAnswer answer : request.getAnswers()) {
            if (question.equals(answer.getQuestion())) {
                return;
            }
        }
        response.getQuestions().add(question);
    }

    // Del teksten op i ord og tjek om et af dem står på listen.
    // Hele ord, så fx "tag" ikke rammer "tagget" og "el" ikke rammer "eller"
    private boolean containsWord(String text, List<String> words) {
        for (String word : text.split("[^a-zæøå]+")) {
            if (words.contains(word)) {
                return true;
            }
        }
        return false;
    }

    // Står der et tal i teksten, fx "25 m²"?
    private boolean containsNumber(String text) {
        for (char c : text.toCharArray()) {
            if (Character.isDigit(c)) {
                return true;
            }
        }
        return false;
    }
}
