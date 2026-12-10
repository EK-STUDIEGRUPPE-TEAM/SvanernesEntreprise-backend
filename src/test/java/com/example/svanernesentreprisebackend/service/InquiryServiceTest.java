package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.AdminInquiryResponse;
import com.example.svanernesentreprisebackend.dto.InquiryRequest;
import com.example.svanernesentreprisebackend.dto.InquiryResponse;
import com.example.svanernesentreprisebackend.exception.EstimateAlreadyInUseException;
import com.example.svanernesentreprisebackend.exception.EstimateNotFoundException;
import com.example.svanernesentreprisebackend.exception.InquiryNotFoundException;
import com.example.svanernesentreprisebackend.exception.JobTypeNotFoundException;
import com.example.svanernesentreprisebackend.model.Estimate;
import com.example.svanernesentreprisebackend.model.Inquiry;
import com.example.svanernesentreprisebackend.model.InquiryStatus;
import com.example.svanernesentreprisebackend.model.JobType;
import com.example.svanernesentreprisebackend.repository.EstimateRepository;
import com.example.svanernesentreprisebackend.repository.InquiryRepository;
import com.example.svanernesentreprisebackend.repository.JobTypeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InquiryServiceTest {

    @Mock
    private InquiryRepository inquiryRepository;

    @Mock
    private JobTypeRepository jobTypeRepository;

    @Mock
    private EstimateRepository estimateRepository;

    @InjectMocks
    private InquiryService inquiryService;

    @Test
    void createInquiry_shouldSaveAndReturnResponse(){

        // arrange
        InquiryRequest inquiryRequest = new InquiryRequest();
        inquiryRequest.setName("test1");

        //act
        InquiryResponse responses = inquiryService.createInquiry(inquiryRequest);

        //assert
        verify(inquiryRepository, times(1)).save(any(Inquiry.class));
        assertEquals("test1", responses.getName());
        assertNotNull(responses);
    }

    @Test
    void createInquiry_shouldThrowException_whenJobTypeIsNotFound(){

        // arrange
        InquiryRequest inquiryRequest = new InquiryRequest();
        Long jobTypeId = 99L;
        inquiryRequest.setJobTypeId(jobTypeId);

        when(jobTypeRepository.findById(jobTypeId)).thenReturn(Optional.empty());
        //act
        assertThrows(JobTypeNotFoundException.class, () -> inquiryService.createInquiry(inquiryRequest));

        // assert
        verify(inquiryRepository, never()).save(any());
    }

    @Test
    void createInquiry_shouldThrowException_whenEstimateIsNotFound(){

        // arrange
        InquiryRequest inquiryRequest = new InquiryRequest();
        Long estimateId = 99L;
        inquiryRequest.setEstimateId(estimateId);

        when(estimateRepository.findById(estimateId)).thenReturn(Optional.empty());

        //act
        assertThrows(EstimateNotFoundException.class, () -> inquiryService.createInquiry(inquiryRequest));

        // assert
        verify(inquiryRepository, never()).save(any());
    }

    @Test
    void createInquiry_shouldThrowException_whenEstimateIsAlreadyInUse(){

        // arrange
        InquiryRequest inquiryRequest = new InquiryRequest();
        Long estimateId = 5L;
        inquiryRequest.setEstimateId(estimateId);

        Estimate estimate = new Estimate();
        estimate.setId(estimateId);

        when(estimateRepository.findById(estimateId)).thenReturn(Optional.of(estimate));
        when(inquiryRepository.existsByEstimateId(estimateId)).thenReturn(true);

        //act
        assertThrows(EstimateAlreadyInUseException.class, () -> inquiryService.createInquiry(inquiryRequest));

        // assert
        verify(inquiryRepository, never()).save(any());
    }

    @Test
    void createInquiry_shouldUseJobTypeFromEstimate_whenNoJobTypeIsChosen(){

        // arrange
        InquiryRequest inquiryRequest = new InquiryRequest();
        Long estimateId = 5L;
        inquiryRequest.setEstimateId(estimateId);

        JobType jobType = new JobType();
        jobType.setTitle("Nyt klikgulv");

        Estimate estimate = new Estimate();
        estimate.setId(estimateId);
        estimate.setJobType(jobType);

        when(estimateRepository.findById(estimateId)).thenReturn(Optional.of(estimate));

        ArgumentCaptor<Inquiry> inquiryCaptor = ArgumentCaptor.forClass(Inquiry.class);

        //act
        InquiryResponse response = inquiryService.createInquiry(inquiryRequest);

        //assert
        verify(inquiryRepository, times(1)).save(inquiryCaptor.capture());
        assertEquals(jobType, inquiryCaptor.getValue().getJobType());
        assertEquals(estimateId, response.getEstimateId());
    }

    @Test
    void getAllInquiries_shouldReturnAdminInquiryResponses(){

        // arrange
        JobType jobType = new JobType();
        jobType.setTitle("Nyt klikgulv");

        Inquiry inquiryWithJobType = new Inquiry();
        inquiryWithJobType.setName("test1");
        inquiryWithJobType.setJobType(jobType);

        Inquiry inquiryWithoutJobType = new Inquiry();
        inquiryWithoutJobType.setName("test2");

        when(inquiryRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(inquiryWithJobType, inquiryWithoutJobType));

        //act
        List<AdminInquiryResponse> responses = inquiryService.getAllInquiries();

        //assert
        assertEquals(2, responses.size());
        assertEquals("test1", responses.get(0).name());
        assertEquals("Nyt klikgulv", responses.get(0).jobTypeTitle());
        assertNull(responses.get(1).jobTypeTitle());
    }

    @Test
    void changeInquiryStatus_shouldChangeStatusAndSave(){

        // arrange
        Long inquiryId = 1L;
        Inquiry inquiry = new Inquiry();
        inquiry.setInquiryStatus(InquiryStatus.NEW);

        when(inquiryRepository.findById(inquiryId)).thenReturn(Optional.of(inquiry));

        //act
        AdminInquiryResponse response = inquiryService.changeInquiryStatus(inquiryId, InquiryStatus.IN_PROGRESS);

        //assert
        verify(inquiryRepository, times(1)).save(inquiry);
        assertEquals(InquiryStatus.IN_PROGRESS, response.inquiryStatus());
    }

    @Test
    void changeInquiryStatus_shouldThrowException_whenInquiryIsNotFound(){

        // arrange
        Long inquiryId = 99L;

        when(inquiryRepository.findById(inquiryId)).thenReturn(Optional.empty());

        //act
        assertThrows(InquiryNotFoundException.class, () -> inquiryService.changeInquiryStatus(inquiryId, InquiryStatus.IN_PROGRESS));

        // assert
        verify(inquiryRepository, never()).save(any());
    }

}