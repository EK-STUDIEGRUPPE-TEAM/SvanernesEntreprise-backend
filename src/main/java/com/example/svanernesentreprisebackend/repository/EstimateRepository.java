package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.Estimate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstimateRepository extends JpaRepository<Estimate, Long> {

}