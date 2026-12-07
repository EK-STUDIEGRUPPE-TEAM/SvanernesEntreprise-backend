package com.example.svanernesentreprisebackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

@Entity
public class EstimateWorkCost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "estimate_id", nullable = false)
    private Estimate estimate;

    @Column(name = "jobType")
    private String jobType;

    @Column(name = "tradeGroup")
    private String tradeGroup;

    @Column(name = "hours")
    private double hours;

    @Column(name = "price")
    private double price;
}