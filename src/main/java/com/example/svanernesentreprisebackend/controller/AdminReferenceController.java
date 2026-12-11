package com.example.svanernesentreprisebackend.controller;


import com.example.svanernesentreprisebackend.dto.ReferenceRequest;
import com.example.svanernesentreprisebackend.dto.ReferenceResponse;
import com.example.svanernesentreprisebackend.service.ReferenceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/references")
@CrossOrigin
public class AdminReferenceController {

    @Autowired
    private ReferenceService referenceService;

    @GetMapping()
    public List<ReferenceResponse> getAllReferences() {

        return referenceService.getAllReferences();

    }

    @GetMapping("{id}")
    public ReferenceResponse getReference(@PathVariable Long id) {

        return referenceService.getReferenceResponseById(id);

    }

    @PostMapping
    public ResponseEntity<ReferenceResponse> createReference(@Valid @RequestBody ReferenceRequest request) {

        ReferenceResponse referenceResponse = referenceService.createReference(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(referenceResponse);


    }

    @PutMapping("/{id}")
    public ResponseEntity<ReferenceResponse> updateReference(@PathVariable Long id,
                                                             @Valid @RequestBody ReferenceRequest request) {

        ReferenceResponse referenceResponse = referenceService.updateReference(id, request);


        return ResponseEntity.ok(referenceResponse);


    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReference(@PathVariable Long id) {

        referenceService.deleteReferenceById(id);

        return ResponseEntity.noContent().build();


    }


}
