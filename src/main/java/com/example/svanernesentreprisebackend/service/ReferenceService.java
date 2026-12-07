package com.example.svanernesentreprisebackend.service;


import com.example.svanernesentreprisebackend.dto.ReferenceResponse;
import com.example.svanernesentreprisebackend.exception.ReferenceNotFoundException;
import com.example.svanernesentreprisebackend.model.Reference;
import com.example.svanernesentreprisebackend.repository.ReferenceRepository;
import org.hibernate.annotations.processing.Find;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReferenceService {


    private final ReferenceRepository referenceRepository;


    public ReferenceService(ReferenceRepository referenceRepository) {

        this.referenceRepository = referenceRepository;
    }


    public List<ReferenceResponse> getAllVisibleReferences() {

        return referenceRepository.findByVisibleIsTrueOrderByYearDesc()
                .stream()
                .map(ReferenceResponse::from)
                .toList();
    }

    public List<ReferenceResponse> getAllReferences() {

        return referenceRepository.findAll()
                .stream()
                .map(ReferenceResponse::from)
                .toList();
    }


    public ReferenceResponse getVisibleReferenceById(Long id) {
        return referenceRepository.findByIdAndVisibleIsTrue(id)
                .map(ReferenceResponse::from)
                .orElseThrow(() -> new ReferenceNotFoundException("Reference " + id + " findes ikke"));
    }

    private Reference getReferenceById(Long id) {

        return referenceRepository.findById(id)
                .orElseThrow(() -> new ReferenceNotFoundException("Reference " + id + " findes ikke"));
    }











}