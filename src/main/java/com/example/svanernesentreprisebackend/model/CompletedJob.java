package com.example.svanernesentreprisebackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter

@Entity
public class CompletedJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "inquiry_id", nullable = false, unique = true)
    private Inquiry inquiry;

    @Column(name = "scope")
    private String scope;

    @Column(name = "actualHours")
    private double actualHours;

    @Column(name = "finalPrice")
    private double finalPrice;

    @Column(name = "completedDate")
    private LocalDate completedDate;
}