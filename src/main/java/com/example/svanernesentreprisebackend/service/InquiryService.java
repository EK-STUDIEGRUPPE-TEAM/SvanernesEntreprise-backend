package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.AdminInquiryResponse;
import com.example.svanernesentreprisebackend.dto.InquiryRequest;
import com.example.svanernesentreprisebackend.dto.InquiryResponse;
import com.example.svanernesentreprisebackend.exception.EstimateAlreadyInUseException;
import com.example.svanernesentreprisebackend.exception.EstimateNotFoundException;
import com.example.svanernesentreprisebackend.exception.InquiryNotFoundException;
import com.example.svanernesentreprisebackend.exception.JobTypeNotFoundException;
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
import java.util.List;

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
            estimate = estimateRepository.findById(inquiryRequest.getEstimateId()).orElseThrow(() -> new EstimateNotFoundException("Estimat kunne ikke findes."));

            if (inquiryRepository.existsByEstimateId(estimate.getId())){
                throw new EstimateAlreadyInUseException("Dette estimat kan ikke sendes igen. Beregn prisen igen, hvis du vil sende en ny henvendelse.");
            }
        }


        JobType jobType = null;

        if (inquiryRequest.getJobTypeId() != null){
            // Hvis en ugyldig opgavetype bliver sendt ind kaster vi en custom exception
            jobType = jobTypeRepository.findById(inquiryRequest.getJobTypeId()).orElseThrow(() -> new JobTypeNotFoundException("Ugyldig opgavetype."));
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

        LocalDateTime currentTime = LocalDateTime.now();

        inquiry.setInquiryStatus(InquiryStatus.NEW);
        inquiry.setCreatedAt(currentTime);
        inquiry.setConsentDate(currentTime);

        inquiryRepository.save(inquiry);

        InquiryResponse inquiryResponse = new InquiryResponse();
        inquiryResponse.setId(inquiry.getId());
        inquiryResponse.setName(inquiry.getName());
        inquiryResponse.setCreatedAt(inquiry.getCreatedAt());

        if (estimate != null){
            inquiryResponse.setEstimateId(estimate.getId());
        }

        return inquiryResponse;
    }


    public List<AdminInquiryResponse> getAllInquiries() {

        return inquiryRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(AdminInquiryResponse::from)
                .toList();
    }

    public AdminInquiryResponse changeInquiryStatus (Long id, InquiryStatus inquiryStatus){

        Inquiry inquiry = inquiryRepository.findById(id).orElseThrow(() -> new InquiryNotFoundException("Henvendelse kunne ikke findes."));

        inquiry.setInquiryStatus(inquiryStatus);

        inquiryRepository.save(inquiry);

        return AdminInquiryResponse.from(inquiry);
    }
}
