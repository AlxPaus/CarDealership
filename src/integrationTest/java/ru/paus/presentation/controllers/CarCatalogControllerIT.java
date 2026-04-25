package ru.paus.presentation.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import ru.paus.AbstractIntegrationTest;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class CarCatalogControllerIT extends AbstractIntegrationTest {
    @Autowired private MockMvc mockMvc;

    @Test
    void shouldFilterByMultipleParameters() throws Exception {
        mockMvc.perform(get("/api/cars")
                        .with(jwt())
                        .param("brand", "BMW")
                        .param("bodyType", "Внедорожник"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].brand").value("BMW"))
                .andExpect(jsonPath("$[0].bodyType").value("Внедорожник"));
    }
}