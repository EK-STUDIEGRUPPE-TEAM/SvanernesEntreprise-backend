package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ClarificationResponse {

    private boolean needsClarification;
    private List<String> questions = new ArrayList<>();
    private boolean outOfScope; // true hvis firmaet ikke udfører den slags opgave
    private String message;     // venlig besked til kunden

}
