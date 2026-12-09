package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.AdminUserRequest;
import com.example.svanernesentreprisebackend.dto.AdminUserResponse;
import com.example.svanernesentreprisebackend.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Kun brugere med rollen ADMIN kan kalde disse (se SecurityConfig)
@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin
public class AdminController {

    @Autowired
    private AdminUserService adminUserService;

    // GET http://localhost:8080/api/admin/users
    @GetMapping
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminUserService.getAllUsers());
    }

    // POST http://localhost:8080/api/admin/users
    // Body: { "email": "medarbejder@svanerne.dk", "password": "hemmelig123", "role": "MEDARBEJDER" }
    @PostMapping
    public ResponseEntity<AdminUserResponse> createUser(@Valid @RequestBody AdminUserRequest request) {

        AdminUserResponse response = adminUserService.createUser(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
