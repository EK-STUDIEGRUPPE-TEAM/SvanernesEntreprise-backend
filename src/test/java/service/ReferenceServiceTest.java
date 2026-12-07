package service;


import com.example.svanernesentreprisebackend.dto.ReferenceResponse;
import com.example.svanernesentreprisebackend.exception.ReferenceNotFoundException;
import com.example.svanernesentreprisebackend.model.JobType;
import com.example.svanernesentreprisebackend.model.Reference;
import com.example.svanernesentreprisebackend.repository.ReferenceRepository;
import com.example.svanernesentreprisebackend.service.ReferenceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;



@ExtendWith(MockitoExtension.class)
public class ReferenceServiceTest {


    @Mock
    ReferenceRepository referenceRepository;


    @InjectMocks
    ReferenceService referenceService;


    @Test
    void getAllVisibleReferencesReturnsReferenceResponses() {
        //Arrange

        JobType jobTypeGulv = new JobType();
        jobTypeGulv.setId(1L);
        jobTypeGulv.setTitle("Gulv");
        Reference gulv = new Reference();
        gulv.setTitle("Nyt gulv");
        gulv.setCity("Farum");
        gulv.setJobType(jobTypeGulv);

        JobType jobTypeTag = new JobType();
        jobTypeTag.setId(2L);
        jobTypeTag.setTitle("Tag");
        Reference tag = new Reference();
        tag.setTitle("Nyt tag");
        tag.setCity("København S");
        tag.setJobType(jobTypeTag);


        when(referenceRepository.findByVisibleIsTrueOrderByYearDesc()).thenReturn(List.of(gulv, tag));

        //Act

        List<ReferenceResponse> result = referenceService.getAllVisibleReferences();

        //Assert

        assertEquals(2, result.size());
        assertEquals("København S", result.get(1).city());
        assertEquals("Nyt tag", result.get(1).title());
        assertEquals("Nyt gulv", result.get(0).title());
        assertEquals(1L,result.get(0).jobTypeId());

        verify(referenceRepository).findByVisibleIsTrueOrderByYearDesc();
    }


    @Test
    void getVisibleReferenceByIdShouldReturnReferenceResponseWhenReferenceExists() {
        //Arrange

        Long id = 1L;
        JobType jobTypeGulv = new JobType();
        jobTypeGulv.setId(1L);
        jobTypeGulv.setTitle("Gulv");
        Reference gulv = new Reference();
        gulv.setId(id);
        gulv.setTitle("Nyt gulv");
        gulv.setJobType(jobTypeGulv);


        when(referenceRepository.findByIdAndVisibleIsTrue(id)).thenReturn(Optional.of(gulv));

        //Act

        ReferenceResponse result = referenceService.getVisibleReferenceById(id);

        //Assert

        assertEquals(id, result.id());
        assertEquals("Nyt gulv", result.title());
        assertEquals("Gulv", result.jobTypeTitle());
        assertEquals(1L, result.jobTypeId());
        verify(referenceRepository).findByIdAndVisibleIsTrue(id);

    }


    @Test
    void getVisibleReferenceByIdShouldThrowReferenceNotFoundWhenReferenceIsNotFound(){

        //Arrange

        Long id = 1L;

        when(referenceRepository.findByIdAndVisibleIsTrue(id)).thenReturn(Optional.empty());


        //Act
        //Assert

        assertThrows(ReferenceNotFoundException.class, () -> referenceService.getVisibleReferenceById(id));
        verify(referenceRepository).findByIdAndVisibleIsTrue(id);

    }


}
