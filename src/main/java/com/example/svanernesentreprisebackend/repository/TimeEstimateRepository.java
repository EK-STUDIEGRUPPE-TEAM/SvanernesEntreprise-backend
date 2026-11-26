package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.TimeEstimate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TimeEstimateRepository extends JpaRepository<TimeEstimate, Long> {
}
