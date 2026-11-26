package com.example.svanernesentreprisebackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter

@Entity
public class TradeGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "hourly_rate", nullable = false)
    private double hourlyRate;

    @OneToMany(mappedBy = "tradeGroup")
    private List<TimeEstimate> timeEstimates = new ArrayList<>();

}
