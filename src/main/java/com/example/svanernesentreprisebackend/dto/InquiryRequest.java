package com.example.svanernesentreprisebackend.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InquiryRequest {

    @NotBlank(message = "Mangler navn")
    @Size(max = 50, message = "Maks 50 tegn")
    private String name;

    @NotBlank(message = "Mangler email")
    @Size(max = 100, message = "Maks 100 tegn")
    @Email(message = "Ikke gyldig email")
    private String email;

    // 8 cifre uden mellemrum og +45. Frontenden fjerner mellemrum.
    @NotBlank(message = "Mangler telefonnummer")
    @Pattern(regexp = "[0-9]{8}", message = "Telefonnummer skal være 8 cifre")
    private String phoneNumber;

    @NotBlank(message = "Mangler postnummer")
    @Pattern(regexp = "[0-9]{4}", message = "Postnummer skal være 4 cifre")
    private String postalCode;

    @NotBlank(message = "Mangler beskrivelse")
    @Size(max = 1000, message = "Maks 1000 tegn")
    private String description;

    @AssertTrue(message = "Der kræves samtykke")
    private boolean consent;

    private Long jobTypeId;

    //Valgfri: id på det estimat, kunden har fået, så det følger med henvendelsen
    private Long estimateId;
}
