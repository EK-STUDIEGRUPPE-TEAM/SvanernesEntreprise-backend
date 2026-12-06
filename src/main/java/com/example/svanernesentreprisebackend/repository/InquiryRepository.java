package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    // Er dette estimat allerede brugt i en anden henvendelse?
    boolean existsByEstimateId(Long estimatedId);

    List<Inquiry> findAllByOrderByCreatedAtDesc();

}
