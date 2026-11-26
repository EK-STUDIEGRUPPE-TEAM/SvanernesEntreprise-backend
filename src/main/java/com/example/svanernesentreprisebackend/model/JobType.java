package com.example.svanernesentreprisebackend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter

@Entity
public class JobType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "jobType")
    private List<Reference> references = new ArrayList<>();

    @OneToMany(mappedBy = "jobType")
    private List<Inquiry> inquiries = new ArrayList<>();

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private String description;
}

