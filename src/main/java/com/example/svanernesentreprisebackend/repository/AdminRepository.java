package com.example.svanernesentreprisebackend.repository;

import com.example.svanernesentreprisebackend.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {
}
