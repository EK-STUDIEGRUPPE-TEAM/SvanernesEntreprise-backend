package com.example.svanernesentreprisebackend.model;

public enum Role {
    ADMIN,       // må alt, også oprette brugere
    MEDARBEJDER  // må se henvendelser og referencer, men ikke oprette brugere
}
