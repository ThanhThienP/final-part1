package com.atelier.studio;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CommissionSmokeTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createAndFetchCommissionSmokeTest() throws Exception {
        String payload = """
                {
                  "clientName": "Elena Vance",
                  "garmentType": "DRESS",
                  "fabric": "Linen Blend",
                  "measurements": { "bustCm": 88.0, "waistCm": 70.0, "hipCm": 96.0, "lengthCm": 105.0 },
                  "embellishments": ["SILK_LINING", "HIDDEN_POCKETS"],
                  "pricingTier": "APPRENTICE_WORKSHOP"
                }
                """;

        mockMvc.perform(post("/api/commissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.finalTotal").value(191.25))
                .andExpect(jsonPath("$.stage").value("DRAFTED"));
    }
}
