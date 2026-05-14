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

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@Transactional
@Testcontainers
class AssemblyOrderControllerIT extends StorageIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;

    private User warehouseAdmin;
    private UUID sourceOrderId;

    @BeforeEach
    void setup() {
        warehouseAdmin = userRepository.save(new User("WarehouseUser", Role.WAREHOUSE_ADMIN));
        sourceOrderId = UUID.randomUUID();
    }

    @Test
    void shouldCreateAssemblyOrderSuccessfully() throws Exception {
        String requestJson = String.format("{\"sourceOrderId\": \"%s\"}", sourceOrderId);

        mockMvc.perform(post("/api/warehouse/assembly-orders")
                        .with(jwt().jwt(builder -> builder.subject(warehouseAdmin.getId().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_WAREHOUSE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.sourceOrderId").value(sourceOrderId.toString()))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    void shouldReturnForbiddenWhenUserIsClient() throws Exception {
        User client = userRepository.save(new User("JustClient", Role.CLIENT));
        String requestJson = String.format("{\"sourceOrderId\": \"%s\"}", sourceOrderId);

        mockMvc.perform(post("/api/warehouse/assembly-orders")
                        .with(jwt().jwt(builder -> builder.subject(client.getId().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isForbidden());
    }
}