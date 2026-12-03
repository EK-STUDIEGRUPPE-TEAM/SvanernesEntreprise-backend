package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.JobQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobQuestionRepository extends JpaRepository<JobQuestion, Long> {

    List<JobQuestion> findByJobTypeIdOrderBySortOrder(Long jobTypeId);
}
