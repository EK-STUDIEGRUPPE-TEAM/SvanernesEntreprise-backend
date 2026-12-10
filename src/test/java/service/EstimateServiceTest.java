package service;

import com.example.svanernesentreprisebackend.dto.EstimateRequest;
import com.example.svanernesentreprisebackend.dto.EstimateResponse;
import com.example.svanernesentreprisebackend.model.CompletedJob;
import com.example.svanernesentreprisebackend.model.Estimate;
import com.example.svanernesentreprisebackend.model.JobType;
import com.example.svanernesentreprisebackend.model.TimeEstimate;
import com.example.svanernesentreprisebackend.model.TradeGroup;
import com.example.svanernesentreprisebackend.model.EstimateWorkCost;
import com.example.svanernesentreprisebackend.repository.CompletedJobRepository;
import com.example.svanernesentreprisebackend.repository.EstimateAnswerRepository;
import com.example.svanernesentreprisebackend.repository.EstimateRepository;
import com.example.svanernesentreprisebackend.repository.EstimateWorkCostRepository;
import com.example.svanernesentreprisebackend.repository.JobTypeRepository;
import com.example.svanernesentreprisebackend.repository.TimeEstimateRepository;
import com.example.svanernesentreprisebackend.service.EstimateService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EstimateServiceTest {

    @Mock
    JobTypeRepository jobTypeRepository;

    @Mock
    TimeEstimateRepository timeEstimateRepository;

    @Mock
    CompletedJobRepository completedJobRepository;

    @Mock
    EstimateRepository estimateRepository;

    @Mock
    EstimateWorkCostRepository estimateWorkCostRepository;

    @Mock
    EstimateAnswerRepository estimateAnswerRepository;

    @InjectMocks
    EstimateService estimateService;

    // Tester prisinterval inkl. moms
    @Test
    void calculateEstimateReturnsCorrectPriceRangeIncludingVat() {

        // Arrange
        JobType jobType = new JobType();
        jobType.setId(1L);
        jobType.setTitle("Nyt klikgulv");

        TradeGroup tradeGroup = new TradeGroup();
        tradeGroup.setName("Tømrer");
        tradeGroup.setHourlyRate(500.0);

        TimeEstimate timeEstimate = new TimeEstimate();
        timeEstimate.setJobType(jobType);
        timeEstimate.setTradeGroup(tradeGroup);
        timeEstimate.setHoursPerUnit(1.0);
        timeEstimate.setUnit("m²");

        CompletedJob completedJob = new CompletedJob();
        completedJob.setQuantity(25.0);
        completedJob.setStandardHours(25.0);
        completedJob.setActualHours(30.0);

        EstimateRequest request = new EstimateRequest();
        request.setJobTypeId(1L);
        request.setQuantity(25.0);

        when(jobTypeRepository.findById(1L))
                .thenReturn(Optional.of(jobType));

        when(timeEstimateRepository.findByJobTypeId(1L))
                .thenReturn(List.of(timeEstimate));

        when(completedJobRepository.findByInquiryJobTypeId(1L))
                .thenReturn(List.of(completedJob));

        // Act
        EstimateResponse result =
                estimateService.calculateEstimate(request);

        // Assert
        assertNotNull(result);
        assertEquals(18750.0, result.getPriceMin(), 0.01);
        assertEquals(21563.0, result.getPriceMax(), 0.01);
        assertEquals(30.0, result.getHours(), 0.01);
        assertEquals(4, result.getWorkingDays());
        assertFalse(result.isNeedsInspection());

        assertTrue(result.getMessage()
                .contains("ikke et bindende tilbud"));

        assertTrue(result.getMessage()
                .contains("Materialer er ikke medregnet"));

        verify(estimateRepository).save(any(Estimate.class));
    }

    // Tester lønopdelingen ved flere faggrupper
    @Test
    void calculateEstimateReturnsWorkCostsForMultipleTradeGroups() {

        // Arrange
        JobType jobType = new JobType();
        jobType.setId(1L);
        jobType.setTitle("Nyt klikgulv");

        TradeGroup carpenter = new TradeGroup();
        carpenter.setName("Tømrer");
        carpenter.setHourlyRate(500.0);

        TradeGroup painter = new TradeGroup();
        painter.setName("Maler");
        painter.setHourlyRate(300.0);

        TimeEstimate carpenterTime = new TimeEstimate();
        carpenterTime.setJobType(jobType);
        carpenterTime.setTradeGroup(carpenter);
        carpenterTime.setHoursPerUnit(1.0);
        carpenterTime.setUnit("m²");

        TimeEstimate painterTime = new TimeEstimate();
        painterTime.setJobType(jobType);
        painterTime.setTradeGroup(painter);
        painterTime.setHoursPerUnit(0.5);
        painterTime.setUnit("m²");

        CompletedJob completedJob = new CompletedJob();
        completedJob.setQuantity(25.0);
        completedJob.setStandardHours(25.0);
        completedJob.setActualHours(30.0);

        EstimateRequest request = new EstimateRequest();
        request.setJobTypeId(1L);
        request.setQuantity(25.0);

        when(jobTypeRepository.findById(1L))
                .thenReturn(Optional.of(jobType));

        when(timeEstimateRepository.findByJobTypeId(1L))
                .thenReturn(List.of(carpenterTime, painterTime));

        when(completedJobRepository.findByInquiryJobTypeId(1L))
                .thenReturn(List.of(completedJob));

        // Act
        EstimateResponse result =
                estimateService.calculateEstimate(request);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getWorkCosts().size());

        assertEquals("Nyt klikgulv",
                result.getWorkCosts().get(0).getJobType());

        assertEquals("Tømrer",
                result.getWorkCosts().get(0).getTradeGroup());

        assertEquals(30.0,
                result.getWorkCosts().get(0).getHours(), 0.01);

        assertEquals(18750.0,
                result.getWorkCosts().get(0).getPrice(), 0.01);

        assertEquals("Nyt klikgulv",
                result.getWorkCosts().get(1).getJobType());

        assertEquals("Maler",
                result.getWorkCosts().get(1).getTradeGroup());

        assertEquals(15.0,
                result.getWorkCosts().get(1).getHours(), 0.01);

        assertEquals(5625.0,
                result.getWorkCosts().get(1).getPrice(), 0.01);

        assertEquals(45.0, result.getHours(), 0.01);
        assertEquals(24375.0, result.getPriceMin(), 0.01);
        assertEquals(28031.0, result.getPriceMax(), 0.01);
        assertEquals(6, result.getWorkingDays());

        verify(estimateWorkCostRepository, times(2))
                .save(any(EstimateWorkCost.class));
    }

    // Tester besigtigelse ved manglende tidsnormer
    @Test
    void calculateEstimateRequiresInspectionWhenNoTimeEstimatesExist() {

        // Arrange
        JobType jobType = new JobType();
        jobType.setId(2L);
        jobType.setTitle("El-arbejde");

        EstimateRequest request = new EstimateRequest();
        request.setJobTypeId(2L);
        request.setQuantity(25.0);

        when(jobTypeRepository.findById(2L))
                .thenReturn(Optional.of(jobType));

        when(timeEstimateRepository.findByJobTypeId(2L))
                .thenReturn(List.of());

        // Act
        EstimateResponse result =
                estimateService.calculateEstimate(request);

        // Assert
        assertNotNull(result);
        assertTrue(result.isNeedsInspection());
        assertNull(result.getPriceMin());
        assertNull(result.getPriceMax());
        assertTrue(result.getWorkCosts().isEmpty());

        assertTrue(result.getMessage().contains("besigtigelse"));

        verify(estimateRepository, never()).save(any());
        verify(estimateWorkCostRepository, never()).save(any());
    }
}