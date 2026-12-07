package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.AttachmentResponse;
import com.example.svanernesentreprisebackend.exception.InquiryNotFoundException;
import com.example.svanernesentreprisebackend.exception.InvalidAttachmentException;
import com.example.svanernesentreprisebackend.model.Attachment;
import com.example.svanernesentreprisebackend.model.Inquiry;
import com.example.svanernesentreprisebackend.repository.AttachmentRepository;
import com.example.svanernesentreprisebackend.repository.InquiryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AttachmentService {

    @Autowired
    private AttachmentRepository attachmentRepository;

    @Autowired
    private InquiryRepository inquiryRepository;

    // Mappen hvor billederne gemmes på serveren
    @Value("${upload.dir:uploads}")
    private String uploadDir;

    public static final int MAX_FILES = 5;
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB

    public List<AttachmentResponse> addAttachments(Long inquiryId, List<MultipartFile> files) {

        Inquiry inquiry = inquiryRepository.findById(inquiryId)
                .orElseThrow(() -> new InquiryNotFoundException("Henvendelsen kunne ikke findes."));

        if (files == null || files.isEmpty()) {
            throw new InvalidAttachmentException("Vælg mindst ét billede.");
        }

        // Højst 5 billeder i alt - også hvis kunden sender dem i flere omgange
        int existing = attachmentRepository.countByInquiryId(inquiryId);
        if (existing + files.size() > MAX_FILES) {
            throw new InvalidAttachmentException("Du kan højst vedhæfte " + MAX_FILES + " billeder.");
        }

        // Tjek alle filer først, så vi ikke gemmer halvdelen og afviser resten
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new InvalidAttachmentException("En af filerne er tom.");
            }
            if (file.getSize() > MAX_FILE_SIZE) {
                throw new InvalidAttachmentException("Billedet " + file.getOriginalFilename()
                        + " er for stort. Hvert billede må højst være 10 MB.");
            }
            if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
                throw new InvalidAttachmentException("Filen " + file.getOriginalFilename()
                        + " er ikke et billede.");
            }
        }

        List<AttachmentResponse> responses = new ArrayList<>();
        for (MultipartFile file : files) {
            String fileName = saveFile(file);

            Attachment attachment = new Attachment();
            attachment.setInquiry(inquiry);
            attachment.setFilePath(fileName);
            attachmentRepository.save(attachment);

            AttachmentResponse response = new AttachmentResponse();
            response.setId(attachment.getId());
            response.setFileName(fileName);
            responses.add(response);
        }
        return responses;
    }

    // Gemmer filen med et tilfældigt navn, så kundens filnavn aldrig bruges som sti
    private String saveFile(MultipartFile file) {
        String extension = "";
        String originalName = file.getOriginalFilename();
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
            if (!extension.matches("\\.[a-z0-9]{1,5}")) {
                extension = "";
            }
        }
        String fileName = UUID.randomUUID() + extension;

        try (InputStream input = file.getInputStream()) {
            Path folder = Path.of(uploadDir);
            Files.createDirectories(folder);
            Files.copy(input, folder.resolve(fileName));
        } catch (IOException e) {
            throw new RuntimeException("Billedet kunne ikke gemmes.", e);
        }
        return fileName;
    }
}
