package com.empresa.turnos.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class MarcacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listarPorFiltrosOk() throws Exception {
        mockMvc.perform(get("/api/marcaciones")
                        .param("desde", "2025-01-01")
                        .param("hasta", "2025-01-31"))
                .andExpect(status().isOk());
    }
}



