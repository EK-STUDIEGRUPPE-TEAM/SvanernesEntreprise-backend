package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkCost {

    private String jobType;
    private String tradeGroup;
    private double hours;
    private double price;
}