package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

}