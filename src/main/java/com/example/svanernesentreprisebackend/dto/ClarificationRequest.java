package com.example.svanernesentreprisebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ClarificationRequest {

    @NotBlank(message = "Mangler beskrivelse")
    @Size(min = 10, max = 1000, message = "Beskrivelsen skal være mellem 10 og 1000 tegn")
    private String description;

    private List<QuestionAnswer> answers = new ArrayList<>();

}
