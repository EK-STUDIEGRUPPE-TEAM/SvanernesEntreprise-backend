package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.JobType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobTypeRepository extends JpaRepository<JobType, Long> {
}
