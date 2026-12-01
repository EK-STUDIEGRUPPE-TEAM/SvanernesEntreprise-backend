package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.EstimateRequest;
import com.example.svanernesentreprisebackend.dto.EstimateResponse;
import com.example.svanernesentreprisebackend.service.EstimateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/estimates")
@CrossOrigin
public class EstimateController {

    @Autowired
    private EstimateService estimateService;

    // POST http://localhost:8080/api/estimates
    // Body: { "jobTypeId": 1, "quantity": 25, "inputData": "Nyt gulv i stuen" }
    @PostMapping
    public ResponseEntity<EstimateResponse> createEstimate(@RequestBody EstimateRequest request){

        if (request.getJobTypeId() == null || request.getQuantity() <= 0){
            return ResponseEntity.badRequest().build();
        }

        EstimateResponse response = estimateService.calculateEstimate(request);
        if (response == null){
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }
}
