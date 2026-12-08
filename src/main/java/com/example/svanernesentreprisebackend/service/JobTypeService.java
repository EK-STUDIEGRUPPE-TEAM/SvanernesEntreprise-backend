package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.JobTypeRequest;
import com.example.svanernesentreprisebackend.dto.JobTypeResponse;
import com.example.svanernesentreprisebackend.model.JobQuestion;
import com.example.svanernesentreprisebackend.model.JobType;
import com.example.svanernesentreprisebackend.repository.JobQuestionRepository;
import com.example.svanernesentreprisebackend.repository.JobTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class JobTypeService {

    @Autowired
    private JobTypeRepository jobTypeRepository;

    @Autowired
    private JobQuestionRepository jobQuestionRepository;

    // Alle opgavetyper, som kunden kan vælge imellem
    public List<JobTypeResponse> getAllJobTypes() {
        List<JobTypeResponse> responses = new ArrayList<>();
        for (JobType jobType : jobTypeRepository.findAll()) {
            responses.add(toResponse(jobType));
        }
        return responses;
    }

    // Én opgavetype med dens guidede spørgsmål
    public JobTypeResponse getJobType(Long id) {
        JobType jobType = jobTypeRepository.findById(id).orElse(null);
        if (jobType == null) {
            return null;
        }
        return toResponse(jobType);
    }

    // Opretter en ny opgavetype
    public JobTypeResponse createJobType(JobTypeRequest request) {

        JobType jobType = new JobType();

        jobType.setTitle(request.getTitle());
        jobType.setDescription(request.getDescription());

        jobTypeRepository.save(jobType);

        return toResponse(jobType);
    }

    // Opdaterer en eksisterende opgavetype
    public JobTypeResponse updateJobType(Long id, JobTypeRequest request) {

        JobType jobType = jobTypeRepository.findById(id).orElse(null);

        if (jobType == null) {
            return null;
        }

        jobType.setTitle(request.getTitle());
        jobType.setDescription(request.getDescription());

        jobTypeRepository.save(jobType);

        return toResponse(jobType);
    }

    private JobTypeResponse toResponse(JobType jobType) {
        JobTypeResponse response = new JobTypeResponse();
        response.setId(jobType.getId());
        response.setTitle(jobType.getTitle());
        response.setDescription(jobType.getDescription());

        // Spørgsmålene afhænger af opgavetypen
        List<JobQuestion> questions = jobQuestionRepository.findByJobTypeIdOrderBySortOrder(jobType.getId());
        for (JobQuestion question : questions) {
            response.getQuestions().add(question.getText());
        }
        return response;
    }
}