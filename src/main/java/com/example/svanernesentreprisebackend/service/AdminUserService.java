package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.AdminUserRequest;
import com.example.svanernesentreprisebackend.dto.AdminUserResponse;
import com.example.svanernesentreprisebackend.exception.EmailAlreadyInUseException;
import com.example.svanernesentreprisebackend.model.Admin;
import com.example.svanernesentreprisebackend.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminUserService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AdminUserResponse createUser(AdminUserRequest request) {

        // To brugere må ikke have samme email, for emailen bruges til login
        if (adminRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailAlreadyInUseException("Der findes allerede en bruger med denne email.");
        }

        Admin admin = new Admin();
        admin.setEmail(request.getEmail());
        // Passwordet hashes, ligesom ved test-admin i InitData
        admin.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        admin.setRole(request.getRole());
        adminRepository.save(admin);

        return toResponse(admin);
    }

    public List<AdminUserResponse> getAllUsers() {
        List<AdminUserResponse> responses = new ArrayList<>();
        for (Admin admin : adminRepository.findAll()) {
            responses.add(toResponse(admin));
        }
        return responses;
    }

    private AdminUserResponse toResponse(Admin admin) {
        AdminUserResponse response = new AdminUserResponse();
        response.setId(admin.getId());
        response.setEmail(admin.getEmail());
        response.setRole(admin.getRole());
        return response;
    }
}
