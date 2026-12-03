package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.InquiryRequest;
import com.example.svanernesentreprisebackend.dto.InquiryResponse;
import com.example.svanernesentreprisebackend.model.Estimate;
import com.example.svanernesentreprisebackend.model.Inquiry;
import com.example.svanernesentreprisebackend.model.InquiryStatus;
import com.example.svanernesentreprisebackend.model.JobType;
import com.example.svanernesentreprisebackend.repository.EstimateRepository;
import com.example.svanernesentreprisebackend.repository.InquiryRepository;
import com.example.svanernesentreprisebackend.repository.JobTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class InquiryService {

    @Autowired
    private InquiryRepository inquiryRepository;

    @Autowired
    private JobTypeRepository jobTypeRepository;

    @Autowired
    private EstimateRepository estimateRepository;


    public InquiryResponse createInquiry(InquiryRequest inquiryRequest) {

        Estimate estimate = null;
        if (inquiryRequest.getEstimateId() != null){
            estimate = estimateRepository.findById(inquiryRequest.getEstimateId()).orElse(null);

            if (estimate == null){
                return null; //estimatet findes ikke
            }

            if (inquiryRepository.existsByEstimateId(estimate.getId())){
                return null; //estimatet er allerede sendt som en henvendelse
            }
        }


        JobType jobType = null;

        if (inquiryRequest.getJobTypeId() != null){
            jobType = jobTypeRepository.findById(inquiryRequest.getJobTypeId()).orElse(null);
        }

        //Opgavetypen følger med estimatet, hvis kunden ikke selv har valgt en
        if (jobType == null && estimate != null){
            jobType = estimate.getJobType();
        }

        // Data fra kunden
        Inquiry inquiry = new Inquiry();
        inquiry.setName(inquiryRequest.getName());
        inquiry.setEmail(inquiryRequest.getEmail());
        inquiry.setPhoneNumber(inquiryRequest.getPhoneNumber());
        inquiry.setPostalCode(inquiryRequest.getPostalCode());
        inquiry.setDescription(inquiryRequest.getDescription());
        inquiry.setJobType(jobType);
        inquiry.setEstimate(estimate);

        // Data sat af server
        inquiry.setInquiryStatus(InquiryStatus.NEW);
        inquiry.setCreatedAt(LocalDateTime.now());
        inquiry.setConsentDate(LocalDateTime.now());


        inquiryRepository.save(inquiry);

        InquiryResponse inquiryResponse = new InquiryResponse();
        inquiryResponse.setId(inquiry.getId());
        inquiryResponse.setName(inquiry.getName());
        inquiryResponse.setCreatedAt(inquiry.getCreatedAt());

        //Returnerer null hvis kunden har sendt et estimatId, som ikke findes eller allerede er brugt
        if (estimate != null){
            inquiryResponse.setEstimateId(estimate.getId());
        }

        return inquiryResponse;
    }




}
