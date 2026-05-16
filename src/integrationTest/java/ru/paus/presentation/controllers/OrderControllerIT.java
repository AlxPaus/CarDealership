package ru.paus.presentation.controllers;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import ru.paus.AbstractIntegrationTest;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.car.DetailCategory;
import ru.paus.domain.exceptions.IncompatibleComponentException;
import ru.paus.domain.exceptions.WrongStateException;
import ru.paus.domain.user.Role;
import ru.paus.domain.user.User;
import ru.paus.infrastructure.repository.CarRepository;
import ru.paus.infrastructure.repository.DetailRepository;
import ru.paus.infrastructure.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Transactional
class OrderControllerIT extends AbstractIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private CarRepository carRepository;
    @Autowired private DetailRepository detailRepository;

    private User client;
    private User manager;
    private Car car;
    private Detail compatibleDetail;
    private Detail incompatibleDetail;

    @BeforeEach
    void setup() {
        client = userRepository.save(new User("TestClient", Role.CLIENT));
        manager = userRepository.save(new User("TestManager", Role.MANAGER));
        car = carRepository.save(new Car("Lada", "Vesta", 1500000L));

        compatibleDetail = new Detail(DetailCategory.COLOR, "Black Matte");
        compatibleDetail.addCompatible(car.getCarName(), 50000L);
        compatibleDetail = detailRepository.save(compatibleDetail);

        incompatibleDetail = new Detail(DetailCategory.WHEELS, "Offroad 22-inch");
        incompatibleDetail = detailRepository.save(incompatibleDetail);
    }

    private RequestPostProcessor clientJwt() {
        return jwt().jwt(builder -> builder.subject(client.getId().toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    private RequestPostProcessor managerJwt() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_MANAGER"));
    }

    private RequestPostProcessor warehouseAdminJwt() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_WAREHOUSE_ADMIN"));
    }

    @Test
    void shouldFollowInStockOrderLifecycle() throws Exception {
        String createOrderJson = String.format("{\"carId\": \"%s\", \"managerId\": \"%s\"}",
                car.getId(), manager.getId());

        MvcResult result = mockMvc.perform(post("/api/orders/stock")
                        .with(clientJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOrderJson))
                .andExpect(status().isOk())
                .andReturn();

        String realOrderId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/api/orders/stock/" + realOrderId + "/approve")
                        .with(warehouseAdminJwt()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/orders/stock/" + realOrderId + "/wait-for-payment")
                        .with(managerJwt()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/orders/stock/" + realOrderId + "/pay")
                        .with(clientJwt()))
                .andExpect(status().isOk());
    }

    @Test
    void shouldThrowExceptionWhenPayingUnapprovedOrder() throws Exception {
        String createOrderJson = String.format("{\"carId\": \"%s\", \"managerId\": \"%s\"}",
                car.getId(), manager.getId());

        MvcResult result = mockMvc.perform(post("/api/orders/stock")
                        .with(clientJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOrderJson))
                .andExpect(status().isOk())
                .andReturn();

        String realOrderId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        ServletException exception = assertThrows(ServletException.class, () ->
                mockMvc.perform(post("/api/orders/stock/" + realOrderId + "/pay")
                        .with(clientJwt())));

        assertInstanceOf(WrongStateException.class, exception.getCause());
    }

    @Test
    void shouldCreateCustomOrderAndAddCompatibleDetail() throws Exception {
        String createOrderJson = String.format("{\"carId\": \"%s\", \"managerId\": \"%s\"}",
                car.getId(), manager.getId());

        MvcResult result = mockMvc.perform(post("/api/orders/custom")
                        .with(clientJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOrderJson))
                .andExpect(status().isOk())
                .andReturn();

        String customOrderId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        String addDetailJson = String.format("{\"detailId\": \"%s\"}", compatibleDetail.getId());
        mockMvc.perform(post("/api/orders/custom/" + customOrderId + "/details")
                        .with(clientJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addDetailJson))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/orders/custom/" + customOrderId + "/approve")
                        .with(warehouseAdminJwt()))
                .andExpect(status().isOk());
    }

    @Test
    void shouldThrowExceptionWhenAddingIncompatibleDetail() throws Exception {
        String createOrderJson = String.format("{\"carId\": \"%s\", \"managerId\": \"%s\"}",
                car.getId(), manager.getId());

        MvcResult result = mockMvc.perform(post("/api/orders/custom")
                        .with(clientJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOrderJson))
                .andExpect(status().isOk())
                .andReturn();

        String customOrderId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        String addDetailJson = String.format("{\"detailId\": \"%s\"}", incompatibleDetail.getId());
        ServletException exception = assertThrows(ServletException.class, () ->
                mockMvc.perform(post("/api/orders/custom/" + customOrderId + "/details")
                        .with(clientJwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addDetailJson)));

        assertInstanceOf(IncompatibleComponentException.class, exception.getCause());
    }
}