package ru.paus.presentation.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.paus.OrderIntegrationTest;
import ru.paus.common.domain.user.Role;
import ru.paus.common.domain.user.User;
import ru.paus.order.repository.CustomOrderRepository;
import ru.paus.order.repository.InStockOrderRepository;
import ru.paus.common.repository.UserRepository;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Transactional
@Testcontainers
class OrderControllerIT extends OrderIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private InStockOrderRepository inStockOrderRepo;
    @Autowired private CustomOrderRepository customOrderRepo;

    private User client;
    private User manager;
    private UUID externalCarId;

    @BeforeEach
    void setup() {
        client = userRepository.save(new User("TestClient", Role.CLIENT));
        manager = userRepository.save(new User("TestManager", Role.MANAGER));
        externalCarId = UUID.randomUUID();
    }

    private RequestPostProcessor clientJwt() {
        return jwt().jwt(builder -> builder.subject(client.getId().toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Test
    void shouldCreateInStockOrderSuccessfully() throws Exception {
        String createOrderJson = String.format("{\"carId\": \"%s\", \"managerId\": \"%s\"}",
                externalCarId, manager.getId());

        mockMvc.perform(post("/api/orders/stock")
                        .with(clientJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOrderJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void shouldCreateCustomOrderSuccessfully() throws Exception {
        String createOrderJson = String.format("{\"carId\": \"%s\", \"managerId\": \"%s\"}",
                externalCarId, manager.getId());

        mockMvc.perform(post("/api/orders/custom")
                        .with(clientJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOrderJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void shouldReturnClientOrdersWhenRequested() throws Exception {
        String createOrderJson = String.format("{\"carId\": \"%s\", \"managerId\": \"%s\"}",
                externalCarId, manager.getId());

        mockMvc.perform(post("/api/orders/stock")
                        .with(clientJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOrderJson))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/orders/stock")
                        .with(clientJwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void shouldForbidClientFromAccessingManagerEndpoints() throws Exception {
        mockMvc.perform(post("/api/orders/stock/" + UUID.randomUUID() + "/wait-for-payment")
                        .with(clientJwt()))
                .andExpect(status().isForbidden());
    }
}