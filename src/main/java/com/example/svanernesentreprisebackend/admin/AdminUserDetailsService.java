package com.example.svanernesentreprisebackend.admin;

import com.example.svanernesentreprisebackend.model.Admin;
import com.example.svanernesentreprisebackend.repository.AdminRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;

    public AdminUserDetailsService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException{
        // Hvis brugeren ikke findes kaster vi UsernameNotFoundException
        Admin admin = adminRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Bruger ikke fundet."));

        return User.withUsername(email).password(admin.getPasswordHash()).roles("ADMIN").build();
    }
}
