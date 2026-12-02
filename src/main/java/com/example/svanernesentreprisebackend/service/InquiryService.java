package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.InquiryRequest;
import com.example.svanernesentreprisebackend.dto.InquiryResponse;
import com.example.svanernesentreprisebackend.model.Inquiry;
import com.example.svanernesentreprisebackend.model.InquiryStatus;
import com.example.svanernesentreprisebackend.model.JobType;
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

    public InquiryResponse createInquiry(InquiryRequest inquiryRequest) {

        JobType jobType = null;

        if (inquiryRequest.getJobTypeId() != null){
            jobType = jobTypeRepository.findById(inquiryRequest.getJobTypeId()).orElse(null);
        }

        // Data fra kunden
        Inquiry inquiry = new Inquiry();
        inquiry.setName(inquiryRequest.getName());
        inquiry.setEmail(inquiryRequest.getEmail());
        inquiry.setPhoneNumber(inquiryRequest.getPhoneNumber());
        inquiry.setPostalCode(inquiryRequest.getPostalCode());
        inquiry.setDescription(inquiryRequest.getDescription());
        inquiry.setJobType(jobType);

        // Data sat af server
        inquiry.setInquiryStatus(InquiryStatus.NEW);
        inquiry.setCreatedAt(LocalDateTime.now());
        inquiry.setConsentDate(LocalDateTime.now());


        inquiryRepository.save(inquiry);

        InquiryResponse inquiryResponse = new InquiryResponse();
        inquiryResponse.setId(inquiry.getId());
        inquiryResponse.setName(inquiry.getName());
        inquiryResponse.setCreatedAt(inquiry.getCreatedAt());

        return inquiryResponse;
    }

}
