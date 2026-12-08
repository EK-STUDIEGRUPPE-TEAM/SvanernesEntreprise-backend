package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TimeEstimateRequest {

    private Long jobTypeId;
    private Long tradeGroupId;
    private String unit;
    private Double hoursPerUnit;
}