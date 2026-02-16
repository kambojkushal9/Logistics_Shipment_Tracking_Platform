package com.logistics.platform.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.logistics.platform.config.JwtService;
import com.logistics.platform.dto.request.LoginRequest;
import com.logistics.platform.dto.request.RegisterRequest;
import com.logistics.platform.dto.response.AuthResponse;
import com.logistics.platform.repository.UserRepository;
import com.logistics.platform.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private AuthService authService;
    @MockBean
    private JwtService jwtService;
    @MockBean
    private UserRepository userRepository;

    @Test
    void register_shouldReturn201WithToken() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Test User").email("test@example.com").password("password123").build();

        AuthResponse response = AuthResponse.builder()
                .token("jwt-token").email("test@example.com").fullName("Test User").role("CUSTOMER").build();

        when(authService.register(any())).thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void login_shouldReturn200WithToken() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com").password("password123").build();

        AuthResponse response = AuthResponse.builder()
                .token("jwt-token").email("test@example.com").role("ADMIN").build();

        when(authService.login(any())).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"));
    }

    @Test
    void register_shouldReturn400ForInvalidInput() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("").email("not-an-email").password("short").build();

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
