package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.CreateInquiryRequest;
import com.example.svanernesentreprisebackend.dto.InquiryResponse;
import com.example.svanernesentreprisebackend.repository.InquiryRepository;
import com.example.svanernesentreprisebackend.repository.JobTypeRepository;
import org.springframework.stereotype.Service;

@Service
public class InquiryService {

    private final InquiryRepository inquiryRepository;

    private final JobTypeRepository jobTypeRepository;

    public InquiryService(InquiryRepository inquiryRepository, JobTypeRepository jobTypeRepository) {
        this.inquiryRepository = inquiryRepository;
        this.jobTypeRepository = jobTypeRepository;
    }
}
