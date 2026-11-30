package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class InquiryResponse {

    private Long id;

    private String name;

    private LocalDateTime createdAt;

}
