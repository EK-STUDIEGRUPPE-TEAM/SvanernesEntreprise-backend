package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TradeGroupResponse {

    private Long id;
    private String name;
    private double hourlyRate;
}