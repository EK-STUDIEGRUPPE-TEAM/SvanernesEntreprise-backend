package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.Reference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.sql.Ref;
import java.util.List;

public interface ReferenceRepository extends JpaRepository<Reference, Long> {


    List<Reference> findByVisibleIsTrueOrderByYearDesc();


}
