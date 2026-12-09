package com.example.svanernesentreprisebackend.dto;

import com.example.svanernesentreprisebackend.model.Inquiry;
import com.example.svanernesentreprisebackend.model.InquiryStatus;

import java.time.LocalDateTime;

public record AdminInquiryResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String postalCode,
        String description,
        InquiryStatus inquiryStatus,
        LocalDateTime consentDate,
        LocalDateTime createdAt,
        String jobTypeTitle
) {

    public static AdminInquiryResponse from(Inquiry inquiry) {

        return new AdminInquiryResponse(
                inquiry.getId(),
                inquiry.getName(),
                inquiry.getEmail(),
                inquiry.getPhoneNumber(),
                inquiry.getPostalCode(),
                inquiry.getDescription(),
                inquiry.getInquiryStatus(),
                inquiry.getConsentDate(),
                inquiry.getCreatedAt(),
                inquiry.getJobType() != null ? inquiry.getJobType().getTitle() : null
        );

    }
}
