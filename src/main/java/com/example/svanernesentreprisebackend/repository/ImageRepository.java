package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.Image;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<Image, Long> {
}
