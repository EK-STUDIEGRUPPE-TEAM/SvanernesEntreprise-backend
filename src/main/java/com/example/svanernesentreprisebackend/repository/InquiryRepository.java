package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
}
