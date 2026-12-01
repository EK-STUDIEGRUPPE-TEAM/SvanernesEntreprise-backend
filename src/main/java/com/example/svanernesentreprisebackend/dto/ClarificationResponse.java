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

}
