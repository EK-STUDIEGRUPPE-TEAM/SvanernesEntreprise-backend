package com.example.svanernesentreprisebackend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EstimateRequest {

    @NotNull(message = "jobTypeId skal angives")
    private Long jobTypeId;

    @Positive(message = "quantity skal være større end 0")
    private double quantity; // fx antal m²

    @Size(max = 500, message = "inputData må højst være 500 tegn")
    private String inputData; // kundens beskrivelse (valgfri)

}
