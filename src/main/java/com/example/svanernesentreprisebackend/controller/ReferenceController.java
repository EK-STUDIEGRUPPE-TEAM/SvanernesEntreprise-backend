package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.ReferenceResponse;
import com.example.svanernesentreprisebackend.service.ReferenceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/references")
@CrossOrigin
public class ReferenceController {

    private final ReferenceService referenceService;

    public ReferenceController(ReferenceService referenceService) {
        this.referenceService = referenceService;
    }


    @GetMapping
    public List<ReferenceResponse> getVisibleReferences() {
        return referenceService.getAllVisibleReferences();
    }


    @GetMapping("/{id}")
    public ReferenceResponse getVisibleReference(@PathVariable Long id) {
        return referenceService.getVisibleReferenceById(id);
    }






}