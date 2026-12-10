package com.example.svanernesentreprisebackend.dto;


import jakarta.validation.constraints.*;

public record ReferenceRequest(

        @NotBlank(message = "Titel skal udfyldes")
        @Size(max = 100, message = "Titel må max være 100 tegn")
        String title,
        @Size(max = 255, message = "Beskrivelsen må max være 255 tegn")
        String description,
        @NotBlank(message = "By skal udfyldes")
        @Size(max = 100, message = "By må max være 100 tegn")
        String city,
        @NotNull(message = "Årstal skal udfyldes")
        @Min(value = 1900, message = "Årstal må ikke være før 1900")
        @Max(value = 2100, message = "Årstal kan ikke være efter 2100")
        Integer year,
        @Positive
        @NotNull(message = "ID for jobtype skal udfyldes")
        Long jobTypeId,
        boolean visible


) {
}
