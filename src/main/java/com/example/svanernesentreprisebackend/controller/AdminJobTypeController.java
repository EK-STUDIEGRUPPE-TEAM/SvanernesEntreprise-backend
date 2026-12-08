package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.JobTypeRequest;
import com.example.svanernesentreprisebackend.dto.JobTypeResponse;
import com.example.svanernesentreprisebackend.service.JobTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/job-types")
@CrossOrigin
public class AdminJobTypeController {

    @Autowired
    private JobTypeService jobTypeService;

    // Henter alle opgavetyper til administrationen
    @GetMapping
    public ResponseEntity<List<JobTypeResponse>> getAllJobTypes() {

        return ResponseEntity.ok(jobTypeService.getAllJobTypes());
    }

    // Opretter en ny opgavetype
    @PostMapping
    public ResponseEntity<JobTypeResponse> createJobType(
            @RequestBody JobTypeRequest request) {

        if (!isValid(request)) {
            return ResponseEntity.badRequest().build();
        }

        JobTypeResponse response =
                jobTypeService.createJobType(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Opdaterer en eksisterende opgavetype
    @PutMapping("/{id}")
    public ResponseEntity<JobTypeResponse> updateJobType(
            @PathVariable Long id,
            @RequestBody JobTypeRequest request) {

        if (!isValid(request)) {
            return ResponseEntity.badRequest().build();
        }

        JobTypeResponse response =
                jobTypeService.updateJobType(id, request);

        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }

    // Kontrollerer, at titel og beskrivelse er gyldige
    private boolean isValid(JobTypeRequest request) {

        return request.getTitle() != null
                && !request.getTitle().isBlank()
                && request.getTitle().length() <= 100
                && request.getDescription() != null
                && !request.getDescription().isBlank()
                && request.getDescription().length() <= 255;
    }
}