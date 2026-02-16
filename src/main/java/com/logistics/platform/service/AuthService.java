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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        // Determine role
        Role role = Role.CUSTOMER;
        if (request.getRole() != null) {
            try {
                role = Role.valueOf(request.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid role: " + request.getRole());
            }
        }

        // Create or find company
        Company company = null;
        if (request.getCompanyName() != null && !request.getCompanyName().isBlank()) {
            company = Company.builder()
                    .name(request.getCompanyName())
                    .build();
            company = companyRepository.save(company);
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .role(role)
                .company(company)
                .build();

        user = userRepository.save(user);

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name(),
                company != null ? company.getId().toString() : null);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .companyId(company != null ? company.getId().toString() : null)
                .companyName(company != null ? company.getName() : null)
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid email or password");
        }

        Company company = user.getCompany();
        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name(),
                company != null ? company.getId().toString() : null);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .companyId(company != null ? company.getId().toString() : null)
                .companyName(company != null ? company.getName() : null)
                .build();
    }
}
