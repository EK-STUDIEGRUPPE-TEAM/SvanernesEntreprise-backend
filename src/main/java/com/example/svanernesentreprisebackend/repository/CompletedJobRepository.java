package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.CompletedJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompletedJobRepository extends JpaRepository<CompletedJob, Long> {

    List<CompletedJob> findByInquiryJobTypeId(Long jobTypeId);
}