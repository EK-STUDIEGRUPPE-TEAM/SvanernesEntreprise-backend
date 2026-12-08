package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.TimeEstimateRequest;
import com.example.svanernesentreprisebackend.dto.TimeEstimateResponse;
import com.example.svanernesentreprisebackend.service.TimeEstimateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/time-estimates")
@CrossOrigin
public class AdminTimeEstimateController {

    @Autowired
    private TimeEstimateService timeEstimateService;

    // Henter alle tidsestimater
    @GetMapping
    public ResponseEntity<List<TimeEstimateResponse>> getAllTimeEstimates() {

        return ResponseEntity.ok(timeEstimateService.getAllTimeEstimates());
    }

    // Opretter en tidsnorm for en opgavetype
    @PostMapping
    public ResponseEntity<TimeEstimateResponse> createTimeEstimate(
            @RequestBody TimeEstimateRequest request) {

        // Kontrollerer administratorens input
        if (request.getJobTypeId() == null
                || request.getTradeGroupId() == null
                || request.getUnit() == null
                || request.getUnit().isBlank()
                || request.getUnit().length() > 255
                || request.getHoursPerUnit() == null
                || !Double.isFinite(request.getHoursPerUnit())
                || request.getHoursPerUnit() <= 0) {

            return ResponseEntity.badRequest().build();
        }

// Forhindrer dubletter og forskellige måleenheder
        if (timeEstimateService.hasConflictingTimeEstimate(request)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        TimeEstimateResponse response =
                timeEstimateService.createTimeEstimate(request);

        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Ændrer tidsforbruget for en arbejdsopgave
    @PutMapping("/{id}")
    public ResponseEntity<TimeEstimateResponse> updateHoursPerUnit(
            @PathVariable Long id,
            @RequestBody TimeEstimateRequest request) {

        // Kontrollerer, at tidsforbruget er gyldigt
        if (request.getHoursPerUnit() == null
                || !Double.isFinite(request.getHoursPerUnit())
                || request.getHoursPerUnit() <= 0) {

            return ResponseEntity.badRequest().build();
        }

        TimeEstimateResponse response =
                timeEstimateService.updateHoursPerUnit(
                        id, request.getHoursPerUnit());

        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }
}