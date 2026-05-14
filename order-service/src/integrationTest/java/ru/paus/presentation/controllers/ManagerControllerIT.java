package ru.paus.presentation.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.paus.OrderIntegrationTest;
import ru.paus.order.domain.stock.InStockOrder;
import ru.paus.common.domain.user.Role;
import ru.paus.common.domain.user.User;
import ru.paus.order.repository.InStockOrderRepository;
import ru.paus.common.repository.UserRepository;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Transactional
@Testcontainers
class ManagerControllerIT extends OrderIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private InStockOrderRepository inStockOrderRepository;

    private User manager;
    private User client;

    @BeforeEach
    void setup() {
        manager = userRepository.saveAndFlush(new User("TestManager", Role.MANAGER));
        client = userRepository.saveAndFlush(new User("TestClient", Role.CLIENT));

        UUID dummyCarId = UUID.randomUUID();
        inStockOrderRepository.saveAndFlush(new InStockOrder(client, manager, dummyCarId));
    }

    @Test
    void shouldReturnInStockOrdersForManager() throws Exception {
        mockMvc.perform(get("/api/manager/orders/stock")
                        .with(jwt().jwt(builder -> builder.subject(manager.getId().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void shouldDenyAccessToOrdersForClient() throws Exception {
        mockMvc.perform(get("/api/manager/orders/stock")
                        .with(jwt().jwt(builder -> builder.subject(client.getId().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }
}