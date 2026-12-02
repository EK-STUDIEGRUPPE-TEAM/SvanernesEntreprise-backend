package com.example.svanernesentreprisebackend.service;


import com.example.svanernesentreprisebackend.model.Reference;
import com.example.svanernesentreprisebackend.repository.ReferenceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReferenceService {

    private final ReferenceRepository referenceRepository;



    public ReferenceService(ReferenceRepository referenceRepository){

        this.referenceRepository = referenceRepository;
    }



    public List<Reference> getAllReferences(){

        return referenceRepository.findAll();
    }

    public List<Reference> getVisibleReferences(){

        return referenceRepository.findByVisibleIsTrueOrderByYearDesc();
    }







}
