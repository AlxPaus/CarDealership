package ru.paus.presentation.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.paus.StorageIntegrationTest;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@Testcontainers
class CarCatalogControllerIT extends StorageIntegrationTest {

    @Autowired private MockMvc mockMvc;

    @Test
    void shouldFilterByMultipleParameters() throws Exception {
        mockMvc.perform(get("/api/cars")
                        .with(jwt())
                        .param("brand", "BMW")
                        .param("bodyType", "Внедорожник"))
                .andExpect(status().isOk());
    }
}