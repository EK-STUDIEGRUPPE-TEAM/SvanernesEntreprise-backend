package service;

import com.example.svanernesentreprisebackend.dto.AdminUserRequest;
import com.example.svanernesentreprisebackend.dto.AdminUserResponse;
import com.example.svanernesentreprisebackend.exception.EmailAlreadyInUseException;
import com.example.svanernesentreprisebackend.model.Admin;
import com.example.svanernesentreprisebackend.model.Role;
import com.example.svanernesentreprisebackend.repository.AdminRepository;
import com.example.svanernesentreprisebackend.service.AdminUserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class AdminUserServiceTest {


    @Mock
    AdminRepository adminRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    AdminUserService adminUserService;


    private AdminUserRequest request(String email, Role role) {
        AdminUserRequest request = new AdminUserRequest();
        request.setEmail(email);
        request.setPassword("hemmelig123");
        request.setRole(role);
        return request;
    }


    @Test
    void createUserSavesUserWithRoleAndHashedPassword() {

        //Arrange
        when(adminRepository.findByEmail("mette@svanerne.dk")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("hemmelig123")).thenReturn("hashet");

        //Act
        AdminUserResponse result = adminUserService.createUser(request("mette@svanerne.dk", Role.MEDARBEJDER));

        //Assert
        ArgumentCaptor<Admin> saved = ArgumentCaptor.forClass(Admin.class);
        verify(adminRepository).save(saved.capture());

        assertEquals(Role.MEDARBEJDER, saved.getValue().getRole());
        assertEquals("hashet", saved.getValue().getPasswordHash());
        assertEquals("mette@svanerne.dk", result.getEmail());
        assertEquals(Role.MEDARBEJDER, result.getRole());
    }


    @Test
    void createUserThrowsWhenEmailAlreadyExists() {

        //Arrange
        when(adminRepository.findByEmail("admin@svanerne.dk")).thenReturn(Optional.of(new Admin()));

        //Act + Assert
        assertThrows(EmailAlreadyInUseException.class,
                () -> adminUserService.createUser(request("admin@svanerne.dk", Role.ADMIN)));

        verify(adminRepository, never()).save(any());
    }


    @Test
    void getAllUsersReturnsUsersWithRoles() {

        //Arrange
        Admin admin = new Admin();
        admin.setEmail("admin@svanerne.dk");
        admin.setRole(Role.ADMIN);
        Admin medarbejder = new Admin();
        medarbejder.setEmail("mette@svanerne.dk");
        medarbejder.setRole(Role.MEDARBEJDER);
        when(adminRepository.findAll()).thenReturn(List.of(admin, medarbejder));

        //Act
        List<AdminUserResponse> result = adminUserService.getAllUsers();

        //Assert
        assertEquals(2, result.size());
        assertEquals(Role.ADMIN, result.get(0).getRole());
        assertEquals(Role.MEDARBEJDER, result.get(1).getRole());
    }


}
