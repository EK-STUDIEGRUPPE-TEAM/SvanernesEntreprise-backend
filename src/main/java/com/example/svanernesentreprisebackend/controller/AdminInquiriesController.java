package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.AdminInquiryResponse;
import com.example.svanernesentreprisebackend.service.InquiryService;
import org.springframework.beans.factory.annotation.Autowired;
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

}
