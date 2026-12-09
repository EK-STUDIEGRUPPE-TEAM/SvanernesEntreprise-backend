package service;


import com.example.svanernesentreprisebackend.dto.ReferenceRequest;
import com.example.svanernesentreprisebackend.dto.ReferenceResponse;
import com.example.svanernesentreprisebackend.exception.JobTypeNotFoundException;
import com.example.svanernesentreprisebackend.exception.ReferenceNotFoundException;
import com.example.svanernesentreprisebackend.model.JobType;
import com.example.svanernesentreprisebackend.model.Reference;
import com.example.svanernesentreprisebackend.repository.JobTypeRepository;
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
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class ReferenceServiceTest {


    @Mock
    ReferenceRepository referenceRepository;


    @InjectMocks
    ReferenceService referenceService;

    @Mock
    JobTypeRepository jobTypeRepository;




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

    @Test
     void getReferenceResponseByIdShouldReturnReferenceResponse() {

        //Arrange

         Long id = 1L;
         JobType jobTypeGulv = new JobType();
         jobTypeGulv.setId(3L);
         jobTypeGulv.setTitle("Gulv");

         Reference gulv = new Reference();
         gulv.setId(id);
         gulv.setTitle("Nyt gulv");
         gulv.setCity("Farum");
         gulv.setJobType(jobTypeGulv);
         gulv.setVisible(false);

         when(referenceRepository.findById(gulv.getId())).thenReturn(Optional.of(gulv));

         //Act

         ReferenceResponse result = referenceService.getReferenceResponseById(id);

         //Assert

         assertEquals(id, result.id());
         assertEquals("Nyt gulv", result.title());
         assertEquals("Gulv", result.jobTypeTitle());
         assertEquals(3L, result.jobTypeId());
         assertFalse(result.visible());
         verify(referenceRepository).findById(id);


    }


    @Test
    void deleteReferenceByIdShouldDeleteReferenceWhenReferenceExists() {
        // Arrange
        Long id = 1L;
        Reference gulv = new Reference();
        gulv.setId(id);

        when(referenceRepository.findById(id)).thenReturn(Optional.of(gulv));

        // Act
        referenceService.deleteReferenceById(id);

        // Assert
        verify(referenceRepository).findById(id);
        verify(referenceRepository).delete(gulv);
    }

    @Test
    void deleteReferenceByIdShouldThrowReferenceNotFoundWhenReferenceDoesNotExist() {
        // Arrange
        Long id = 1L;
        when(referenceRepository.findById(id)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ReferenceNotFoundException.class,
                () -> referenceService.deleteReferenceById(id));

        // Assert
        verify(referenceRepository).findById(id);
        verify(referenceRepository, never()).delete(any(Reference.class));
    }

    @Test
    void createReferenceShouldSaveAndReturnReferenceWhenJobTypeExists() {
        // Arrange
        Long jobTypeId = 3L;
        JobType jobTypeGulv = new JobType();
        jobTypeGulv.setId(jobTypeId);
        jobTypeGulv.setTitle("Gulv");

        ReferenceRequest request = new ReferenceRequest(
                "Nyt gulv", "Klikgulv i stuen", "Farum", 2024, jobTypeId, true);

        when(jobTypeRepository.findById(jobTypeId)).thenReturn(Optional.of(jobTypeGulv));
        when(referenceRepository.save(any(Reference.class))).thenAnswer(invocation -> {
            Reference saved = invocation.getArgument(0);
            saved.setId(10L);          // lader som om databasen giver et id
            return saved;
        });

        // Act
        ReferenceResponse result = referenceService.createReference(request);

        // Assert
        assertEquals(10L, result.id());
        assertEquals("Nyt gulv", result.title());
        assertEquals("Farum", result.city());
        assertEquals(2024, result.year());
        assertEquals("Gulv", result.jobTypeTitle());
        assertEquals(jobTypeId, result.jobTypeId());
        assertTrue(result.visible());
        verify(referenceRepository).save(any(Reference.class));
    }

    @Test
    void createReferenceShouldThrowJobTypeNotFoundWhenJobTypeDoesNotExist() {
        // Arrange
        Long jobTypeId = 99L;
        ReferenceRequest request = new ReferenceRequest(
                "Nyt gulv", "Klikgulv i stuen", "Farum", 2024, jobTypeId, true);

        when(jobTypeRepository.findById(jobTypeId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(JobTypeNotFoundException.class,
                () -> referenceService.createReference(request));

        // Assert
        verify(referenceRepository, never()).save(any(Reference.class));
    }

    @Test
    void updateReferenceShouldUpdateFieldsWhenReferenceAndJobTypeExist() {
        // Arrange
        Long id = 1L;
        JobType oldJobType = new JobType();
        oldJobType.setId(3L);
        oldJobType.setTitle("Gulv");

        Reference existing = new Reference();
        existing.setId(id);
        existing.setTitle("Gammel titel");
        existing.setCity("Farum");
        existing.setYear(2020);
        existing.setJobType(oldJobType);
        existing.setVisible(true);

        Long newJobTypeId = 5L;
        JobType newJobType = new JobType();
        newJobType.setId(newJobTypeId);
        newJobType.setTitle("Tag");

        ReferenceRequest request = new ReferenceRequest(
                "Ny titel", "Ny beskrivelse", "Roskilde", 2025, newJobTypeId, false);

        when(referenceRepository.findById(id)).thenReturn(Optional.of(existing));
        when(jobTypeRepository.findById(newJobTypeId)).thenReturn(Optional.of(newJobType));
        when(referenceRepository.save(any(Reference.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ReferenceResponse result = referenceService.updateReference(id, request);

        // Assert
        assertEquals(id, result.id());               // samme reference, ikke en ny
        assertEquals("Ny titel", result.title());
        assertEquals("Roskilde", result.city());
        assertEquals(2025, result.year());
        assertEquals("Tag", result.jobTypeTitle());
        assertEquals(newJobTypeId, result.jobTypeId());
        assertFalse(result.visible());
        verify(referenceRepository).save(existing);
    }

    @Test
    void updateReferenceShouldThrowReferenceNotFoundWhenReferenceDoesNotExist() {
        // Arrange
        Long id = 1L;
        ReferenceRequest request = new ReferenceRequest(
                "Ny titel", "Ny beskrivelse", "Roskilde", 2025, 3L, true);

        when(referenceRepository.findById(id)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ReferenceNotFoundException.class,
                () -> referenceService.updateReference(id, request));

        // Assert
        verify(jobTypeRepository, never()).findById(any());
        verify(referenceRepository, never()).save(any(Reference.class));
    }

    @Test
    void updateReferenceShouldThrowJobTypeNotFoundWhenJobTypeDoesNotExist() {
        // Arrange
        Long id = 1L;
        Reference existing = new Reference();
        existing.setId(id);

        Long jobTypeId = 99L;
        ReferenceRequest request = new ReferenceRequest(
                "Ny titel", "Ny beskrivelse", "Roskilde", 2025, jobTypeId, true);

        when(referenceRepository.findById(id)).thenReturn(Optional.of(existing));
        when(jobTypeRepository.findById(jobTypeId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(JobTypeNotFoundException.class,
                () -> referenceService.updateReference(id, request));

        // Assert
        verify(referenceRepository, never()).save(any(Reference.class));
    }

    @Test
    void getAllReferencesShouldReturnAllReferencesIncludingHidden() {
        // Arrange
        JobType jobTypeGulv = new JobType();
        jobTypeGulv.setId(3L);
        jobTypeGulv.setTitle("Gulv");

        Reference visible = new Reference();
        visible.setId(1L);
        visible.setTitle("Synlig");
        visible.setJobType(jobTypeGulv);
        visible.setVisible(true);

        Reference hidden = new Reference();
        hidden.setId(2L);
        hidden.setTitle("Skjult");
        hidden.setJobType(jobTypeGulv);
        hidden.setVisible(false);

        when(referenceRepository.findAllByOrderByYearDesc()).thenReturn(List.of(visible, hidden));

        // Act
        List<ReferenceResponse> result = referenceService.getAllReferences();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Synlig", result.get(0).title());
        assertTrue(result.get(0).visible());
        assertEquals("Skjult", result.get(1).title());
        assertFalse(result.get(1).visible());
        verify(referenceRepository).findAllByOrderByYearDesc();
    }





}
