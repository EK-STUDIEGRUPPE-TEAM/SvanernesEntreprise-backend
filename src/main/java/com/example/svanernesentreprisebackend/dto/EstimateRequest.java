package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EstimateRequest {

    private Long jobTypeId;
    private double quantity; // fx antal m²
    private String inputData; // kundens beskrivelse (valgfri)

}
