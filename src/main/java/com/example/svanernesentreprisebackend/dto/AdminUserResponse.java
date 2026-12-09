package com.example.svanernesentreprisebackend.dto;

import com.example.svanernesentreprisebackend.model.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUserResponse {

    private Long id;
    private String email;
    private Role role;
    // Passwordet sendes aldrig tilbage

}
