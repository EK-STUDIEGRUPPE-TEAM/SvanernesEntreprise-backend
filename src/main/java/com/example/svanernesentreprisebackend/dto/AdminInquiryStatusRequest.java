package com.example.svanernesentreprisebackend.dto;

import com.example.svanernesentreprisebackend.model.InquiryStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminInquiryStatusRequest {

    @NotNull(message = "Mangler status")
    private InquiryStatus inquiryStatus;

}
