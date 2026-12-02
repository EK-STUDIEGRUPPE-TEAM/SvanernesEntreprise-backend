package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.InquiryRequest;
import com.example.svanernesentreprisebackend.dto.InquiryResponse;
import com.example.svanernesentreprisebackend.exception.JobTypeNotFoundException;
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
            // Hvis en ugyldig opgavetype bliver sendt ind kaster vi en custom exception
            jobType = jobTypeRepository.findById(inquiryRequest.getJobTypeId()).orElseThrow(() -> new JobTypeNotFoundException("Ugyldig opgavetype."));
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
        LocalDateTime currentTime = LocalDateTime.now();

        inquiry.setInquiryStatus(InquiryStatus.NEW);
        inquiry.setCreatedAt(currentTime);
        inquiry.setConsentDate(currentTime);

        inquiryRepository.save(inquiry);

        InquiryResponse inquiryResponse = new InquiryResponse();
        inquiryResponse.setId(inquiry.getId());
        inquiryResponse.setName(inquiry.getName());
        inquiryResponse.setCreatedAt(inquiry.getCreatedAt());

        return inquiryResponse;
    }

}
