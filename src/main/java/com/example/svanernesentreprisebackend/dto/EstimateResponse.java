package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EstimateResponse {

    private Long estimateId;
    private String jobType;
    private double quantity;
    private double hours;
    private double priceMin;
    private double priceMax;

}
