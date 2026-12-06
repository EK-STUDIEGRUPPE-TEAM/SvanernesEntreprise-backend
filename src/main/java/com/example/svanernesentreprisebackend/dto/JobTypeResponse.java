package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class JobTypeResponse {

    private Long id;
    private String title;
    private String description;
    private List<String> questions = new ArrayList<>();

}
