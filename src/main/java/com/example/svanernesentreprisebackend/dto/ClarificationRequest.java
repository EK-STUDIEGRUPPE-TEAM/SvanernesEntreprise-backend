package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ClarificationRequest {

    private String description;
    private List<ClarificationAnswer> answers = new ArrayList<>();

}
