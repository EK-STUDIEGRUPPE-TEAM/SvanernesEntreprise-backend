package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.Reference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReferenceRepository extends JpaRepository<Reference, Long> {


    List<Reference> findByVisibleIsTrueOrderByYearDesc();


    Optional<Reference> findByIdAndVisibleIsTrue(Long id);

    List<Reference> id(Long id);

    List<Reference> findAllByOrderByYearDesc();
}
