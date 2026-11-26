package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.JobType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobTypeRepository extends JpaRepository<JobType, Long> {
}
