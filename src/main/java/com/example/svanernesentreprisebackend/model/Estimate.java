package com.example.svanernesentreprisebackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter

@Entity
public class Estimate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "job_type_id", nullable = false)
    private JobType jobType;

    // Mængde i jobtypens enhed (fx m²), som kunden har angivet
    @Column(name = "quantity")
    private double quantity;

    @Column(name = "inputData")
    private String inputData;

    @Column(name = "priceMin")
    private double priceMin;

    @Column(name = "priceMax")
    private double priceMax;

    @Column(name = "createdAt")
    private LocalDateTime createdAt;
}