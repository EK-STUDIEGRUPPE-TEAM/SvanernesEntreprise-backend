package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TimeEstimateResponse {

    private Long id;
    private Long jobTypeId;
    private String jobType;
    private Long tradeGroupId;
    private String tradeGroup;
    private String unit;
    private double hoursPerUnit;
}