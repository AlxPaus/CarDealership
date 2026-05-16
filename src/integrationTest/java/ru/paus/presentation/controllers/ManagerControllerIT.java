package ru.paus.presentation.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.AbstractIntegrationTest;
import ru.paus.domain.car.Car;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;
import ru.paus.infrastructure.repository.CarRepository;
import ru.paus.infrastructure.repository.InStockOrderRepository;
import ru.paus.infrastructure.repository.UserRepository;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Transactional
class ManagerControllerIT extends AbstractIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private CarRepository carRepository;
    @Autowired private InStockOrderRepository inStockOrderRepository;

    private User manager;
    private User client;

    @BeforeEach
    void setup() {
        manager = userRepository.saveAndFlush(new User("TestManager", Role.MANAGER));
        client = userRepository.saveAndFlush(new User("TestClient", Role.CLIENT));
        Car car = carRepository.saveAndFlush(new Car("BMW", "X5", 5000000L));
        inStockOrderRepository.saveAndFlush(new InStockOrder(client, manager, car));
    }

    @Test
    void shouldReturnInStockOrdersForManager() throws Exception {
        mockMvc.perform(get("/api/manager/orders/stock")
                        .with(jwt().jwt(builder -> builder.subject(manager.getId().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].carName").value("BMW X5"));
    }

    @Test
    void shouldDenyAccessToOrdersForClient() throws Exception {
        mockMvc.perform(get("/api/manager/orders/stock")
                        .with(jwt().jwt(builder -> builder.subject(client.getId().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }
}