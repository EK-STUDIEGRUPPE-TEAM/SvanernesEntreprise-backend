package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.AttachmentResponse;
import com.example.svanernesentreprisebackend.service.AttachmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/inquiries")
@CrossOrigin
public class AttachmentController {

    @Autowired
    private AttachmentService attachmentService;

    // POST http://localhost:8080/api/inquiries/1/attachments
    // Body: form-data med op til 5 filer, alle med nøglen "files"
    @PostMapping("/{inquiryId}/attachments")
    public ResponseEntity<List<AttachmentResponse>> addAttachments(@PathVariable Long inquiryId,
                                                                   @RequestParam(value = "files", required = false) List<MultipartFile> files) {

        List<AttachmentResponse> responses = attachmentService.addAttachments(inquiryId, files);

        return ResponseEntity.status(HttpStatus.CREATED).body(responses);
    }
}
