package com.logistics.platform.service;

import com.logistics.platform.config.JwtService;
import com.logistics.platform.dto.request.LoginRequest;
import com.logistics.platform.dto.request.RegisterRequest;
import com.logistics.platform.dto.response.AuthResponse;
import com.logistics.platform.entity.Company;
import com.logistics.platform.entity.User;
import com.logistics.platform.entity.enums.Role;
import com.logistics.platform.exception.BadRequestException;
import com.logistics.platform.repository.CompanyRepository;
import com.logistics.platform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @InjectMocks
    private AuthService authService;

    private User testUser;
    private Company testCompany;

    @BeforeEach
    void setUp() {
        testCompany = Company.builder()
                .id(UUID.randomUUID())
                .name("Test Company")
                .build();

        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .passwordHash("hashedpassword")
                .fullName("Test User")
                .role(Role.CUSTOMER)
                .company(testCompany)
                .build();
    }

    @Test
    void register_shouldCreateUserAndReturnToken() {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("New User")
                .email("new@example.com")
                .password("password123")
                .companyName("New Company")
                .role("OPERATIONS")
                .build();

        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(companyRepository.save(any(Company.class))).thenReturn(testCompany);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtService.generateToken(anyString(), anyString(), anyString())).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getEmail()).isEqualTo("test@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldThrowWhenEmailExists() {
        RegisterRequest request = RegisterRequest.builder()
                .email("existing@example.com").password("pass").fullName("Name").build();

        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Email already registered");
    }

    @Test
    void login_shouldReturnTokenForValidCredentials() {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com").password("password123").build();

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "hashedpassword")).thenReturn(true);
        when(jwtService.generateToken(anyString(), anyString(), anyString())).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getRole()).isEqualTo("CUSTOMER");
    }

    @Test
    void login_shouldThrowForInvalidPassword() {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com").password("wrong").build();

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrong", "hashedpassword")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void login_shouldThrowForNonExistentEmail() {
        LoginRequest request = LoginRequest.builder()
                .email("nonexistent@example.com").password("pass").build();

        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadRequestException.class);
    }
}
