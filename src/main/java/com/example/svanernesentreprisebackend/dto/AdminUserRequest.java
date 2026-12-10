package com.example.svanernesentreprisebackend.dto;

import com.example.svanernesentreprisebackend.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUserRequest {

    @NotBlank(message = "Mangler email")
    @Email(message = "Ikke gyldig email")
    private String email;

    @NotBlank(message = "Mangler password")
    @Size(min = 8, message = "Password skal være mindst 8 tegn")
    private String password;

    @NotNull(message = "Mangler rolle")
    private Role role; // ADMIN eller MEDARBEJDER

}
