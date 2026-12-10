package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class EstimateResponse {

    private Long estimateId;
    private String jobType;
    private double quantity;
    private double hours;
    private Integer workingDays;
    private Double priceMin;
    private Double priceMax;
    private boolean needsInspection;
    private String message;

    // Opdeling af arbejdsløn efter opgave og faggruppe
    private List <WorkCost> workCosts = new ArrayList <>();

}
