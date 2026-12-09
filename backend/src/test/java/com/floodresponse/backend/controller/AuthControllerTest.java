package com.floodresponse.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.floodresponse.backend.dto.UserDto;
import com.floodresponse.backend.entity.enums.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testLoginWithSeededAdminAccount() throws Exception {
        UserDto.LoginRequest request = UserDto.LoginRequest.builder()
                .email("raghul.admin@example.com")
                .password("admin123")
                .build();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.token", notNullValue()))
                .andExpect(jsonPath("$.data.user.email", is("raghul.admin@example.com")))
                .andExpect(jsonPath("$.data.user.role", is("ADMIN")));
    }

    @Test
    void testLoginWithSeededCitizenAccount() throws Exception {
        UserDto.LoginRequest request = UserDto.LoginRequest.builder()
                .email("surya@gmail.com")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.token", notNullValue()))
                .andExpect(jsonPath("$.data.user.email", is("surya@gmail.com")))
                .andExpect(jsonPath("$.data.user.name", is("Surya")))
                .andExpect(jsonPath("$.data.user.role", is("CITIZEN")));
    }

    @Test
    void testRegisterNewCitizenAccount() throws Exception {
        String uniqueEmail = "newcitizen_" + System.currentTimeMillis() + "@example.com";
        UserDto.RegisterRequest request = UserDto.RegisterRequest.builder()
                .name("Jane Citizen")
                .email(uniqueEmail)
                .password("securepassword123")
                .phone("+91-9123456789")
                .role(Role.CITIZEN)
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.token", notNullValue()))
                .andExpect(jsonPath("$.data.user.email", is(uniqueEmail)))
                .andExpect(jsonPath("$.data.user.name", is("Jane Citizen")));
    }

    @Test
    void testLoginWithInvalidPasswordReturnsUnauthorized() throws Exception {
        UserDto.LoginRequest request = UserDto.LoginRequest.builder()
                .email("karthik@example.com")
                .password("wrongpassword")
                .build();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
