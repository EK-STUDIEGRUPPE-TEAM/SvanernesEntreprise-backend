package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.TimeEstimate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimeEstimateRepository extends JpaRepository<TimeEstimate, Long> {

    List<TimeEstimate> findByJobTypeId(Long jobTypeId);
}
