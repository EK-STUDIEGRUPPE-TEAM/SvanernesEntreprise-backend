package com.example.svanernesentreprisebackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

@Entity
public class TimeEstimate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "trade_group_id", nullable = false)
    private TradeGroup tradeGroup;


    @ManyToOne
    @JoinColumn(name = "job_type_id", nullable = false)
    private JobType jobType;


    @Column(name = "unit")
    private String unit;

    @Column(name = "hoursPerUnit")
    private double hoursPerUnit;

}
