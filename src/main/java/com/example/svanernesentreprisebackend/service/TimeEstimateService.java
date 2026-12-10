package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.TimeEstimateRequest;
import com.example.svanernesentreprisebackend.dto.TimeEstimateResponse;
import com.example.svanernesentreprisebackend.model.TimeEstimate;
import com.example.svanernesentreprisebackend.model.JobType;
import com.example.svanernesentreprisebackend.model.TradeGroup;
import com.example.svanernesentreprisebackend.repository.TimeEstimateRepository;
import com.example.svanernesentreprisebackend.repository.JobTypeRepository;
import com.example.svanernesentreprisebackend.repository.TradeGroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TimeEstimateService {

    @Autowired
    private TimeEstimateRepository timeEstimateRepository;

    @Autowired
    private JobTypeRepository jobTypeRepository;

    @Autowired
    private TradeGroupRepository tradeGroupRepository;

    // Henter alle arbejdsopgaver og deres tidsforbrug
    public List<TimeEstimateResponse> getAllTimeEstimates() {

        List<TimeEstimateResponse> responses = new ArrayList<>();

        for (TimeEstimate timeEstimate : timeEstimateRepository.findAll()) {
            responses.add(toResponse(timeEstimate));
        }

        return responses;
    }

    // Opdaterer tidsforbruget for en arbejdsopgave
    public TimeEstimateResponse updateHoursPerUnit(Long id, double hoursPerUnit) {

        TimeEstimate timeEstimate =
                timeEstimateRepository.findById(id).orElse(null);

        if (timeEstimate == null) {
            return null;
        }

        timeEstimate.setHoursPerUnit(hoursPerUnit);
        timeEstimateRepository.save(timeEstimate);

        return toResponse(timeEstimate);
    }

    // Kontrollerer dubletter og forskellige måleenheder
    public boolean hasConflictingTimeEstimate(TimeEstimateRequest request) {

        List<TimeEstimate> timeEstimates =
                timeEstimateRepository.findByJobTypeId(request.getJobTypeId());

        for (TimeEstimate timeEstimate : timeEstimates) {

            if (timeEstimate.getTradeGroup().getId()
                    .equals(request.getTradeGroupId())) {
                return true;
            }

            if (!request.getUnit().equals(timeEstimate.getUnit())) {
                return true;
            }
        }

        return false;
    }

    // Tilknytter en faggruppe og et tidsforbrug til en opgavetype
    public TimeEstimateResponse createTimeEstimate(TimeEstimateRequest request) {

        JobType jobType = jobTypeRepository
                .findById(request.getJobTypeId()).orElse(null);

        TradeGroup tradeGroup = tradeGroupRepository
                .findById(request.getTradeGroupId()).orElse(null);

        if (jobType == null || tradeGroup == null) {
            return null;
        }

        TimeEstimate timeEstimate = new TimeEstimate();

        timeEstimate.setJobType(jobType);
        timeEstimate.setTradeGroup(tradeGroup);
        timeEstimate.setUnit(request.getUnit());
        timeEstimate.setHoursPerUnit(request.getHoursPerUnit());

        timeEstimateRepository.save(timeEstimate);

        return toResponse(timeEstimate);
    }

    private TimeEstimateResponse toResponse(TimeEstimate timeEstimate) {

        TimeEstimateResponse response = new TimeEstimateResponse();

        response.setId(timeEstimate.getId());
        response.setJobTypeId(timeEstimate.getJobType().getId());
        response.setJobType(timeEstimate.getJobType().getTitle());
        response.setTradeGroupId(timeEstimate.getTradeGroup().getId());
        response.setTradeGroup(timeEstimate.getTradeGroup().getName());
        response.setUnit(timeEstimate.getUnit());
        response.setHoursPerUnit(timeEstimate.getHoursPerUnit());

        return response;
    }
}