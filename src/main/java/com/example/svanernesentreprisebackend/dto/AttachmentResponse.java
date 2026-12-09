package com.example.svanernesentreprisebackend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AttachmentResponse {

    private Long id;
    private String fileName; // det navn filen har fået på serveren

}
