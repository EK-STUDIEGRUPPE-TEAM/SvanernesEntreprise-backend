package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.JobTypeResponse;
import com.example.svanernesentreprisebackend.service.JobTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job-types")
@CrossOrigin
public class JobTypeController {

    @Autowired
    private JobTypeService jobTypeService;

    // GET http://localhost:8080/api/job-types
    @GetMapping
    public ResponseEntity<List<JobTypeResponse>> getAllJobTypes() {
        return ResponseEntity.ok(jobTypeService.getAllJobTypes());
    }

    // GET http://localhost:8080/api/job-types/1
    @GetMapping("/{id}")
    public ResponseEntity<JobTypeResponse> getJobType(@PathVariable Long id) {
        JobTypeResponse response = jobTypeService.getJobType(id);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }
}
