package com.example.svanernesentreprisebackend;

import com.example.svanernesentreprisebackend.dto.EstimateRequest;
import com.example.svanernesentreprisebackend.dto.EstimateResponse;
import com.example.svanernesentreprisebackend.dto.JobTypeRequest;
import com.example.svanernesentreprisebackend.dto.JobTypeResponse;
import com.example.svanernesentreprisebackend.dto.TimeEstimateRequest;
import com.example.svanernesentreprisebackend.dto.TimeEstimateResponse;
import com.example.svanernesentreprisebackend.model.Estimate;
import com.example.svanernesentreprisebackend.model.EstimateWorkCost;
import com.example.svanernesentreprisebackend.model.TradeGroup;
import com.example.svanernesentreprisebackend.repository.EstimateRepository;
import com.example.svanernesentreprisebackend.repository.TradeGroupRepository;
import com.example.svanernesentreprisebackend.service.EstimateService;
import com.example.svanernesentreprisebackend.service.JobTypeService;
import com.example.svanernesentreprisebackend.service.TimeEstimateService;
import com.example.svanernesentreprisebackend.service.TradeGroupService;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:estimate_integration_test",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
public class EstimateIntegrationTest {

    @Autowired
    private EstimateService estimateService;

    @Autowired
    private TradeGroupService tradeGroupService;

    @Autowired
    private TimeEstimateService timeEstimateService;

    @Autowired
    private JobTypeService jobTypeService;

    @Autowired
    private EstimateRepository estimateRepository;

    @Autowired
    private TradeGroupRepository tradeGroupRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void updatedPriceDataDoesNotChangePreviousEstimates() {

        // Arrange - opretter testdata
        JobTypeRequest jobTypeRequest = new JobTypeRequest();
        jobTypeRequest.setTitle("Test af gulvarbejde");
        jobTypeRequest.setDescription("Opgavetype til integrationstest");

        JobTypeResponse jobType =
                jobTypeService.createJobType(jobTypeRequest);

        TradeGroup tradeGroup = new TradeGroup();
        tradeGroup.setName("Testtømrer");
        tradeGroup.setHourlyRate(500.0);

        tradeGroupRepository.save(tradeGroup);

        TimeEstimateRequest timeRequest = new TimeEstimateRequest();
        timeRequest.setJobTypeId(jobType.getId());
        timeRequest.setTradeGroupId(tradeGroup.getId());
        timeRequest.setUnit("m²");
        timeRequest.setHoursPerUnit(1.0);

        TimeEstimateResponse timeEstimate =
                timeEstimateService.createTimeEstimate(timeRequest);

        EstimateRequest request = new EstimateRequest();
        request.setJobTypeId(jobType.getId());
        request.setQuantity(10.0);

        // Act - beregner det oprindelige estimat
        EstimateResponse firstEstimate =
                estimateService.calculateEstimate(request);

        entityManager.flush();
        entityManager.clear();

        // Ændrer timeprisen og beregner et nyt estimat
        tradeGroupService.updateHourlyRate(
                tradeGroup.getId(), 600.0);

        EstimateResponse secondEstimate =
                estimateService.calculateEstimate(request);

        // Ændrer tidsnormen og beregner igen
        timeEstimateService.updateHoursPerUnit(
                timeEstimate.getId(), 1.5);

        EstimateResponse thirdEstimate =
                estimateService.calculateEstimate(request);

        // Ændrer navnet på opgavetypen
        jobTypeRequest.setTitle("Opdateret gulvarbejde");

        jobTypeService.updateJobType(
                jobType.getId(), jobTypeRequest);

        EstimateResponse fourthEstimate =
                estimateService.calculateEstimate(request);

        // Sikrer, at data læses fra databasen
        entityManager.flush();
        entityManager.clear();

        // Assert - kontrollerer de nye estimater
        assertEquals(6250.0,
                firstEstimate.getPriceMin(), 0.01);

        assertEquals(7500.0,
                secondEstimate.getPriceMin(), 0.01);

        assertEquals(11250.0,
                thirdEstimate.getPriceMin(), 0.01);

        assertEquals(15.0,
                thirdEstimate.getHours(), 0.01);

        assertEquals("Opdateret gulvarbejde",
                fourthEstimate.getJobType());

        // Kontrollerer det oprindelige estimat i databasen
        Estimate savedEstimate = estimateRepository
                .findById(firstEstimate.getEstimateId())
                .orElseThrow();

        assertEquals(6250.0,
                savedEstimate.getPriceMin(), 0.01);

        assertEquals(7188.0,
                savedEstimate.getPriceMax(), 0.01);

        // Kontrollerer den historiske lønopdeling
        EstimateWorkCost savedWorkCost = entityManager
                .createQuery(
                        "SELECT w FROM EstimateWorkCost w " +
                                "WHERE w.estimate.id = :estimateId",
                        EstimateWorkCost.class)
                .setParameter(
                        "estimateId",
                        firstEstimate.getEstimateId())
                .getSingleResult();

        assertEquals("Test af gulvarbejde",
                savedWorkCost.getJobType());

        assertEquals("Testtømrer",
                savedWorkCost.getTradeGroup());

        assertEquals(10.0,
                savedWorkCost.getHours(), 0.01);

        assertEquals(6250.0,
                savedWorkCost.getPrice(), 0.01);
    }

    @Test
    void timeEstimateRejectsConflictingPriceData() {

        // Arrange
        JobTypeRequest jobTypeRequest = new JobTypeRequest();
        jobTypeRequest.setTitle("Test af tidsnormer");
        jobTypeRequest.setDescription("Test af dubletbeskyttelse");

        JobTypeResponse jobType =
                jobTypeService.createJobType(jobTypeRequest);

        TradeGroup carpenter = new TradeGroup();
        carpenter.setName("Testtømrer");
        carpenter.setHourlyRate(500.0);

        tradeGroupRepository.save(carpenter);

        TradeGroup painter = new TradeGroup();
        painter.setName("Testmaler");
        painter.setHourlyRate(300.0);

        tradeGroupRepository.save(painter);

        TimeEstimateRequest request = new TimeEstimateRequest();
        request.setJobTypeId(jobType.getId());
        request.setTradeGroupId(carpenter.getId());
        request.setUnit("m²");
        request.setHoursPerUnit(1.0);

        // Opretter den første tidsnorm
        timeEstimateService.createTimeEstimate(request);

        entityManager.flush();
        entityManager.clear();

        // Act + Assert

        // Samme faggruppe må ikke oprettes igen
        assertTrue(
                timeEstimateService.hasConflictingTimeEstimate(request));

        // En anden faggruppe med forkert måleenhed afvises
        request.setTradeGroupId(painter.getId());
        request.setUnit("meter");

        assertTrue(
                timeEstimateService.hasConflictingTimeEstimate(request));

        // En anden faggruppe med samme måleenhed accepteres
        request.setUnit("m²");
        request.setHoursPerUnit(0.5);

        assertFalse(
                timeEstimateService.hasConflictingTimeEstimate(request));

        TimeEstimateResponse result =
                timeEstimateService.createTimeEstimate(request);

        assertNotNull(result);
        assertEquals(painter.getId(), result.getTradeGroupId());
        assertEquals(0.5, result.getHoursPerUnit(), 0.01);
    }
}