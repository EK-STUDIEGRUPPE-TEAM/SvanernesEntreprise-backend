package com.example.svanernesentreprisebackend.service;


import com.example.svanernesentreprisebackend.dto.ReferenceRequest;
import com.example.svanernesentreprisebackend.dto.ReferenceResponse;
import com.example.svanernesentreprisebackend.exception.JobTypeNotFoundException;
import com.example.svanernesentreprisebackend.exception.ReferenceNotFoundException;
import com.example.svanernesentreprisebackend.model.JobType;
import com.example.svanernesentreprisebackend.model.Reference;
import com.example.svanernesentreprisebackend.repository.JobTypeRepository;
import com.example.svanernesentreprisebackend.repository.ReferenceRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReferenceService {


    private final ReferenceRepository referenceRepository;

    private final JobTypeRepository jobTypeRepository;


    public ReferenceService(ReferenceRepository referenceRepository, JobTypeRepository jobTypeRepository) {

        this.referenceRepository = referenceRepository;
        this.jobTypeRepository = jobTypeRepository;
    }


    public List<ReferenceResponse> getAllVisibleReferences() {

        return referenceRepository.findByVisibleIsTrueOrderByYearDesc()
                .stream()
                .map(ReferenceResponse::from)
                .toList();
    }

    public List<ReferenceResponse> getAllReferences() {

        return referenceRepository.findAllByOrderByYearDesc()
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

    public ReferenceResponse getReferenceResponseById(Long id) {

        return ReferenceResponse.from(getReferenceById(id));

    }


    public void deleteReferenceById(Long id) {

        Reference reference = getReferenceById(id);

        referenceRepository.delete(reference);

    }

    public ReferenceResponse createReference(ReferenceRequest request) {

        Reference reference = new Reference();
        applyRequest(reference, request);

        return ReferenceResponse.from(referenceRepository.save(reference));

    }


    public ReferenceResponse updateReference(Long id, ReferenceRequest request) {

        Reference reference = getReferenceById(id);

        applyRequest(reference, request);

        return ReferenceResponse.from(referenceRepository.save(reference));


    }

    private void applyRequest(Reference reference, ReferenceRequest request) {

        JobType jobType = jobTypeRepository.findById(request.jobTypeId()).orElseThrow(() -> new JobTypeNotFoundException("Jobtype " + request.jobTypeId() + " findes ikke"));


        reference.setJobType(jobType);
        reference.setTitle(request.title());
        reference.setDescription(request.description());
        reference.setCity(request.city());
        reference.setYear(request.year());
        reference.setVisible(request.visible());

    }




}