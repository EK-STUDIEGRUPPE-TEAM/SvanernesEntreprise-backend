package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    // Er dette estimat allerede brugt i en anden henvendelse?
    boolean existsByEstimateId(Long estimatedId);
}
