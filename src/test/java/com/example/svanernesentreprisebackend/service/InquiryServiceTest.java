package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.InquiryRequest;
import com.example.svanernesentreprisebackend.dto.InquiryResponse;
import com.example.svanernesentreprisebackend.exception.JobTypeNotFoundException;
import com.example.svanernesentreprisebackend.model.Inquiry;
import com.example.svanernesentreprisebackend.model.JobType;
import com.example.svanernesentreprisebackend.repository.InquiryRepository;
import com.example.svanernesentreprisebackend.repository.JobTypeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

}