package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.ClarificationRequest;
import com.example.svanernesentreprisebackend.dto.ClarificationResponse;
import com.example.svanernesentreprisebackend.service.ClarificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inquiries")
@CrossOrigin
public class ClarificationController {

    @Autowired
    private ClarificationService clarificationService;

    @PostMapping("/clarify")
    public ResponseEntity<ClarificationResponse> clarify(@RequestBody ClarificationRequest request) {

        String description = request.getDescription();
        if (description == null || description.trim().length() < 10 || description.length() > 1000) {
            return ResponseEntity.badRequest().build();
        }

        ClarificationResponse response = clarificationService.clarify(request);
        if (response == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }

        return ResponseEntity.ok(response);
    }
}
