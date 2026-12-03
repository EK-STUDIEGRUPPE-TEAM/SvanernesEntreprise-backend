package com.example.svanernesentreprisebackend.dto;

import com.example.svanernesentreprisebackend.model.InquiryStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AdminInquiryResponse {

    private Long id;

    private String name;

    private String email;

    private String phoneNumber;

    private String postalCode;

    private String description;

    private InquiryStatus inquiryStatus;

    private LocalDateTime consentDate;

    private LocalDateTime createdAt;

    private String jobTypeTitle;
}
