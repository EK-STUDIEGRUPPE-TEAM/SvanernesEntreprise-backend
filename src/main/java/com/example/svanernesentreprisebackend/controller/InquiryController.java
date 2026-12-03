package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.InquiryRequest;
import com.example.svanernesentreprisebackend.dto.InquiryResponse;
import com.example.svanernesentreprisebackend.service.InquiryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inquiries")
@CrossOrigin
public class InquiryController {

    @Autowired
    private InquiryService inquiryService;

    @PostMapping
    public ResponseEntity<InquiryResponse> createInquiry(@Valid @RequestBody InquiryRequest request) {

        InquiryResponse inquiryResponse = inquiryService.createInquiry(request);

        //null betyder: estimatet findes ikke eller er allerede brugt
        if (inquiryResponse == null){
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(inquiryResponse);
    }
}
