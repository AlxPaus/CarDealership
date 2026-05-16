package ru.paus.presentation.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.AbstractIntegrationTest;
import ru.paus.application.exceptions.AccessDeniedException;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;
import ru.paus.infrastructure.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@Transactional
class WarehouseControllerIT extends AbstractIntegrationTest {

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
                        .header("X-User-Id", admin.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("Audi"));
    }

    @Test
    void shouldReturnForbiddenWhenUserIsNotAdmin() throws Exception {
        String json = "{\"brand\": \"Audi\", \"model\": \"A4\", \"price\": 4000000}";
        mockMvc.perform(post("/api/warehouse/cars")
                        .header("X-User-Id", manager.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(result -> assertInstanceOf(AccessDeniedException.class, result.getResolvedException()));
    }

    @Test
    void shouldCreateDetailWhenUserIsWarehouseAdmin() throws Exception {
        String detailJson = "{\"category\": \"COLOR\", \"name\": \"Space Grey\"}";

        mockMvc.perform(post("/api/warehouse/details")
                        .header("X-User-Id", admin.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(detailJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("COLOR"))
                .andExpect(jsonPath("$.name").value("Space Grey"));
    }
}