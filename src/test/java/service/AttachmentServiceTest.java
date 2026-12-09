package service;

import com.example.svanernesentreprisebackend.dto.AttachmentResponse;
import com.example.svanernesentreprisebackend.exception.InquiryNotFoundException;
import com.example.svanernesentreprisebackend.exception.InvalidAttachmentException;
import com.example.svanernesentreprisebackend.model.Attachment;
import com.example.svanernesentreprisebackend.model.Inquiry;
import com.example.svanernesentreprisebackend.repository.AttachmentRepository;
import com.example.svanernesentreprisebackend.repository.InquiryRepository;
import com.example.svanernesentreprisebackend.service.AttachmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class AttachmentServiceTest {


    @Mock
    AttachmentRepository attachmentRepository;

    @Mock
    InquiryRepository inquiryRepository;

    @InjectMocks
    AttachmentService attachmentService;

    // En midlertidig mappe, så testen ikke gemmer filer i projektet
    @TempDir
    Path tempDir;

    Inquiry inquiry;


    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(attachmentService, "uploadDir", tempDir.toString());
        inquiry = new Inquiry();
        inquiry.setId(1L);
    }

    private MockMultipartFile image(String name, int size) {
        return new MockMultipartFile("files", name, "image/jpeg", new byte[size]);
    }


    @Test
    void addAttachmentsSavesImagesWhenValid() throws Exception {

        //Arrange
        when(inquiryRepository.findById(1L)).thenReturn(Optional.of(inquiry));
        when(attachmentRepository.countByInquiryId(1L)).thenReturn(0);

        //Act
        List<AttachmentResponse> result = attachmentService.addAttachments(1L,
                List.of(image("stue.jpg", 100), image("gulv.jpg", 100)));

        //Assert
        assertEquals(2, result.size());
        assertTrue(result.get(0).getFileName().endsWith(".jpg"));
        assertTrue(Files.exists(tempDir.resolve(result.get(0).getFileName())));
        verify(attachmentRepository, times(2)).save(any(Attachment.class));
    }


    @Test
    void addAttachmentsRejectsMoreThanFiveImages() {

        //Arrange
        when(inquiryRepository.findById(1L)).thenReturn(Optional.of(inquiry));
        when(attachmentRepository.countByInquiryId(1L)).thenReturn(0);
        List<MultipartFile> files = List.of(image("1.jpg", 10), image("2.jpg", 10), image("3.jpg", 10),
                image("4.jpg", 10), image("5.jpg", 10), image("6.jpg", 10));

        //Act + Assert
        InvalidAttachmentException exception = assertThrows(InvalidAttachmentException.class,
                () -> attachmentService.addAttachments(1L, files));

        assertEquals("Du kan højst vedhæfte 5 billeder.", exception.getMessage());
        verify(attachmentRepository, never()).save(any());
    }


    @Test
    void addAttachmentsCountsImagesAlreadyUploaded() {

        //Arrange - kunden har allerede 4 billeder og sender 2 mere
        when(inquiryRepository.findById(1L)).thenReturn(Optional.of(inquiry));
        when(attachmentRepository.countByInquiryId(1L)).thenReturn(4);

        //Act + Assert
        assertThrows(InvalidAttachmentException.class,
                () -> attachmentService.addAttachments(1L, List.of(image("a.jpg", 10), image("b.jpg", 10))));

        verify(attachmentRepository, never()).save(any());
    }


    @Test
    void addAttachmentsRejectsImageOverTenMb() {

        //Arrange
        when(inquiryRepository.findById(1L)).thenReturn(Optional.of(inquiry));
        when(attachmentRepository.countByInquiryId(1L)).thenReturn(0);
        MockMultipartFile bigImage = image("stort.jpg", (int) AttachmentService.MAX_FILE_SIZE + 1);

        //Act + Assert
        InvalidAttachmentException exception = assertThrows(InvalidAttachmentException.class,
                () -> attachmentService.addAttachments(1L, List.of(image("lille.jpg", 10), bigImage)));

        assertTrue(exception.getMessage().contains("for stort"));
        verify(attachmentRepository, never()).save(any());
    }


    @Test
    void addAttachmentsRejectsFilesThatAreNotImages() {

        //Arrange
        when(inquiryRepository.findById(1L)).thenReturn(Optional.of(inquiry));
        when(attachmentRepository.countByInquiryId(1L)).thenReturn(0);
        MockMultipartFile pdf = new MockMultipartFile("files", "tilbud.pdf", "application/pdf", new byte[10]);

        //Act + Assert
        assertThrows(InvalidAttachmentException.class,
                () -> attachmentService.addAttachments(1L, List.of(pdf)));
    }


    @Test
    void addAttachmentsThrowsWhenInquiryDoesNotExist() {

        //Arrange
        when(inquiryRepository.findById(99L)).thenReturn(Optional.empty());

        //Act + Assert
        assertThrows(InquiryNotFoundException.class,
                () -> attachmentService.addAttachments(99L, List.of(image("a.jpg", 10))));
    }


}
