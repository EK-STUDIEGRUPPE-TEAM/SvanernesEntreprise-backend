package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.CreateInquiryRequest;
import com.example.svanernesentreprisebackend.dto.InquiryResponse;
import com.example.svanernesentreprisebackend.repository.InquiryRepository;
import com.example.svanernesentreprisebackend.repository.JobTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InquiryService {

    @Autowired
    private InquiryRepository inquiryRepository;

    @Autowired
    private JobTypeRepository jobTypeRepository;



}
