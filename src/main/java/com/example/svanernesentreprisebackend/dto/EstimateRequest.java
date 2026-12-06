package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
public class EstimateRequest {

    private Long jobTypeId;
    private double quantity; // fx antal m²
    private String inputData; // kundens beskrivelse (valgfri)
    private List<QuestionAnswer> answers = new ArrayList<>(); // svar på de guidede spørgsmål


}
