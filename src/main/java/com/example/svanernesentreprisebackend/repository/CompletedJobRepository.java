package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.CompletedJob;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompletedJobRepository extends JpaRepository<CompletedJob, Long> {

}