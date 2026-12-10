package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.AdminInquiryResponse;
import com.example.svanernesentreprisebackend.dto.AdminInquiryStatusRequest;
import com.example.svanernesentreprisebackend.model.Inquiry;
import com.example.svanernesentreprisebackend.service.InquiryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/inquiries")
@CrossOrigin
public class AdminInquiriesController {

    @Autowired
    private InquiryService inquiryService;

    @GetMapping
    public List<AdminInquiryResponse> getAllInquiries(){
        return inquiryService.getAllInquiries();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<AdminInquiryResponse> changeInquiryStatus(@PathVariable Long id, @Valid @RequestBody AdminInquiryStatusRequest inquiryStatusRequest){

        AdminInquiryResponse adminInquiryResponse = inquiryService.changeInquiryStatus(id, inquiryStatusRequest.getInquiryStatus());

        return ResponseEntity.status(HttpStatus.OK).body(adminInquiryResponse);
    }
}
