package ru.paus.presentation.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.paus.StorageIntegrationTest;
import ru.paus.common.domain.user.Role;
import ru.paus.common.domain.user.User;
import ru.paus.common.repository.UserRepository;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@Transactional
@Testcontainers
class WarehouseControllerIT extends StorageIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;

    private User admin;
    private User manager;

    @BeforeEach
    void setup() {
        admin = userRepository.save(new User("AdminUser", Role.WAREHOUSE_ADMIN));
        manager = userRepository.save(new User("ManagerUser", Role.MANAGER));
    }

    @Test
    void shouldCreateCarWhenUserIsWarehouseAdmin() throws Exception {
        String json = "{\"brand\": \"Audi\", \"model\": \"A4\", \"price\": 4000000}";

        mockMvc.perform(post("/api/warehouse/cars")
                        .with(jwt().jwt(builder -> builder.subject(admin.getId().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_WAREHOUSE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("Audi"));
    }

    @Test
    void shouldReturnForbiddenWhenUserIsNotAdmin() throws Exception {
        String json = "{\"brand\": \"Audi\", \"model\": \"A4\", \"price\": 4000000}";

        mockMvc.perform(post("/api/warehouse/cars")
                        .with(jwt().jwt(builder -> builder.subject(manager.getId().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_MANAGER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldCreateDetailWhenUserIsWarehouseAdmin() throws Exception {
        String detailJson = "{\"category\": \"COLOR\", \"name\": \"Space Grey\"}";

        mockMvc.perform(post("/api/warehouse/details")
                        .with(jwt().jwt(builder -> builder.subject(admin.getId().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_WAREHOUSE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(detailJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("COLOR"))
                .andExpect(jsonPath("$.name").value("Space Grey"));
    }
}