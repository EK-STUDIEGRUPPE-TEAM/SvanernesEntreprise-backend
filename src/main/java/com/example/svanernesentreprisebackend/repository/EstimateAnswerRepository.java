package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.EstimateAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EstimateAnswerRepository extends JpaRepository<EstimateAnswer, Long> {

    List<EstimateAnswer> findByEstimateId(Long estimateId);
}
