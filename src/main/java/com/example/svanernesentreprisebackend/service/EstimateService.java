package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.model.EstimateWorkCost;
import com.example.svanernesentreprisebackend.repository.EstimateWorkCostRepository;
import com.example.svanernesentreprisebackend.dto.EstimateRequest;
import com.example.svanernesentreprisebackend.dto.EstimateResponse;
import com.example.svanernesentreprisebackend.dto.WorkCost;
import com.example.svanernesentreprisebackend.model.CompletedJob;
import com.example.svanernesentreprisebackend.model.Estimate;
import com.example.svanernesentreprisebackend.model.JobType;
import com.example.svanernesentreprisebackend.model.TimeEstimate;
import com.example.svanernesentreprisebackend.repository.CompletedJobRepository;
import com.example.svanernesentreprisebackend.repository.EstimateRepository;
import com.example.svanernesentreprisebackend.repository.JobTypeRepository;
import com.example.svanernesentreprisebackend.repository.TimeEstimateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.example.svanernesentreprisebackend.dto.QuestionAnswer;
import com.example.svanernesentreprisebackend.model.EstimateAnswer;
import com.example.svanernesentreprisebackend.repository.EstimateAnswerRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class EstimateService {

    @Autowired
    private EstimateWorkCostRepository estimateWorkCostRepository;

    @Autowired
    private JobTypeRepository jobTypeRepository;

    @Autowired
    private TimeEstimateRepository timeEstimateRepository;

    @Autowired
    private CompletedJobRepository completedJobRepository;

    @Autowired
    private EstimateRepository estimateRepository;

    public static final double HOURS_PER_WORKING_DAY = 8;

    @Autowired
    private EstimateAnswerRepository estimateAnswerRepository;

    // Sikrer, at estimatet, lønopdelingen og kundens svar gemmes samlet
    @Transactional
    public EstimateResponse calculateEstimate(EstimateRequest request) {

        JobType jobType =
                jobTypeRepository.findById(request.getJobTypeId()).orElse(null);

        if (jobType == null) {
            return null;
        }

        List<TimeEstimate> timeEstimates =
                timeEstimateRepository.findByJobTypeId(jobType.getId());

        if (timeEstimates.isEmpty()) {
            // fx elektriker og VVS - de skal ud og besigtige, så vi giver ingen pris
            return createInspectionResponse(jobType, request.getQuantity());
        }

        double hoursPerUnit = 0;
        double price = 0;

        for (TimeEstimate timeEstimate : timeEstimates) {

            double hours = request.getQuantity()
                    * timeEstimate.getHoursPerUnit();

            hoursPerUnit = hoursPerUnit + timeEstimate.getHoursPerUnit();

            price = price + hours
                    * timeEstimate.getTradeGroup().getHourlyRate();
        }

        double hours = request.getQuantity() * hoursPerUnit;

        double factor = getFactorFromCompletedJobs(jobType.getId());

        hours = hours * factor;
        price = price * factor;

        // Beregner arbejdslønnen for hver faggruppe
        List<WorkCost> workCosts = new ArrayList<>();

        for (TimeEstimate timeEstimate : timeEstimates) {

            double workHours = request.getQuantity()
                    * timeEstimate.getHoursPerUnit() * factor;

            double workPrice = workHours
                    * timeEstimate.getTradeGroup().getHourlyRate() * 1.25;

            WorkCost workCost = new WorkCost();

            workCost.setJobType(jobType.getTitle());
            workCost.setTradeGroup(timeEstimate.getTradeGroup().getName());
            workCost.setHours(workHours);
            workCost.setPrice(workPrice);

            workCosts.add(workCost);
        }

        // Tilføjer 25 % moms med præcis decimalregning
        BigDecimal priceMin = BigDecimal.valueOf(price)
                .multiply(BigDecimal.valueOf(1.25));

        // Tilføjer 15 % til maksimumsprisen, da prisen er vejledende
        BigDecimal priceMax = priceMin
                .multiply(BigDecimal.valueOf(1.15));

        Estimate estimate = new Estimate();

        estimate.setJobType(jobType);
        estimate.setQuantity(request.getQuantity());
        estimate.setInputData(request.getInputData());

        // Afrunder prisintervallet til hele kroner
        estimate.setPriceMin(
                priceMin.setScale(0, RoundingMode.HALF_UP).doubleValue());

        estimate.setPriceMax(
                priceMax.setScale(0, RoundingMode.HALF_UP).doubleValue());

        estimate.setCreatedAt(LocalDateTime.now());

        estimateRepository.save(estimate);

        // Gemmer lønopdelingen, så tidligere estimater ikke ændres
        for (WorkCost workCost : workCosts) {

            EstimateWorkCost savedWorkCost = new EstimateWorkCost();

            savedWorkCost.setEstimate(estimate);
            savedWorkCost.setJobType(workCost.getJobType());
            savedWorkCost.setTradeGroup(workCost.getTradeGroup());
            savedWorkCost.setHours(workCost.getHours());
            savedWorkCost.setPrice(workCost.getPrice());

            estimateWorkCostRepository.save(savedWorkCost);
        }

        // Gem kundens svar på de guidede spørgsmål sammen med estimatet
        for (QuestionAnswer questionAnswer : request.getAnswers()) {

            EstimateAnswer estimateAnswer = new EstimateAnswer();

            estimateAnswer.setEstimate(estimate);
            estimateAnswer.setQuestion(questionAnswer.getQuestion());
            estimateAnswer.setAnswer(questionAnswer.getAnswer());

            estimateAnswerRepository.save(estimateAnswer);
        }

        EstimateResponse response = new EstimateResponse();

        response.setEstimateId(estimate.getId());
        response.setJobType(jobType.getTitle());
        response.setQuantity(request.getQuantity());
        response.setHours(Math.round(hours * 10) / 10.0);
        response.setWorkingDays(
                (int) Math.ceil(hours / HOURS_PER_WORKING_DAY));

        response.setPriceMin(estimate.getPriceMin());
        response.setPriceMax(estimate.getPriceMax());

        // Informerer kunden om, hvad estimatet dækker
        response.setMessage("Estimatet er vejledende og ikke et bindende tilbud. " +
                "Materialer er ikke medregnet.");

        // Sender lønopdelingen med i prisestimatet
        response.setWorkCosts(workCosts);

        return response;
    }

    public double getFactorFromCompletedJobs(Long jobTypeId) {

        List<CompletedJob> completedJobs =
                completedJobRepository.findByInquiryJobTypeId(jobTypeId);

        double actualHours = 0;
        double standardHours = 0;

        // Bruger det oprindelige tidsforbrug fra historiske opgaver
        for (CompletedJob job : completedJobs) {

            if (job.getQuantity() > 0
                    && job.getStandardHours() != null
                    && job.getStandardHours() > 0) {

                actualHours = actualHours + job.getActualHours();
                standardHours = standardHours + job.getStandardHours();
            }
        }

        // Ingen brugbare historiske data
        if (standardHours == 0) {
            return 1.0;
        }

        double factor = actualHours / standardHours;

        if (factor < 0.5) {
            factor = 0.5;
        }

        if (factor > 2.0) {
            factor = 2.0;
        }

        return factor;
    }

    private EstimateResponse createInspectionResponse(
            JobType jobType, double quantity) {

        EstimateResponse response = new EstimateResponse();

        response.setJobType(jobType.getTitle());
        response.setQuantity(quantity);
        response.setNeedsInspection(true);

        response.setMessage(
                "Vi kan ikke give et sikkert prisoverslag på denne opgave. " +
                        "Vi anbefaler en besigtigelse, så vi kan give dig en præcis pris.");

        return response;
    }
}