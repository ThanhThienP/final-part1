package com.atelier.studio;

import com.atelier.studio.infrastructure.ClientFittingAlertListener;
import com.atelier.studio.infrastructure.InMemoryCommissionRepository;
import com.atelier.studio.infrastructure.StudioWorkbenchListener;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CommissionAcceptanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private InMemoryCommissionRepository repository;

    @Autowired
    private StudioWorkbenchListener workbenchListener;

    @Autowired
    private ClientFittingAlertListener clientAlertListener;

    @BeforeEach
    void resetState() {
        repository.clear();
        workbenchListener.clear();
        clientAlertListener.clear();
    }

    private String createDressCommission() throws Exception {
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
        MvcResult result = mockMvc.perform(post("/api/commissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asText();
    }

    @Test
    void AC1_createDecoratedDressWithApprenticeDiscount() throws Exception {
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
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.clientName").value("Elena Vance"))
                .andExpect(jsonPath("$.basePrice").value(160.0))
                .andExpect(jsonPath("$.embellishmentTotal").value(65.0))
                .andExpect(jsonPath("$.subtotal").value(225.0))
                .andExpect(jsonPath("$.finalTotal").value(191.25))
                .andExpect(jsonPath("$.estimatedHours").value(11.0))
                .andExpect(jsonPath("$.stage").value("DRAFTED"));
    }

    @Test
    void AC2_getDressSewingGuideWithEmbellishments() throws Exception {
        String id = createDressCommission();

        mockMvc.perform(get("/api/commissions/{id}/guide", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.commissionId").value(id))
                .andExpect(jsonPath("$.garmentType").value("DRESS"))
                .andExpect(jsonPath("$.estimatedYardageMeters").value(3.0))
                .andExpect(jsonPath("$.seamAllowanceMm").value(15))
                .andExpect(jsonPath("$.steps[*].phase", hasItems(
                        "MEASURE", "PREWASH_LAYOUT", "CUT", "CONSTRUCT", "EMBELLISH", "PRESS_FIT")))
                .andExpect(jsonPath("$.steps[*].instructions", hasItem(containsString("dart"))))
                .andExpect(jsonPath("$.steps[*].instructions", hasItem(containsString("zipper"))))
                .andExpect(jsonPath("$.steps[*].title", hasItems(
                        "Attach Silk Lining", "Insert Hidden In-Seam Pockets")));
    }

    @Test
    void AC3_rejectInvalidCommissionRequestAndStoreNothing() throws Exception {
        String badGarment = """
                {
                  "clientName": "Elena Vance",
                  "garmentType": "CAPE",
                  "fabric": "Wool",
                  "measurements": { "bustCm": 88.0, "waistCm": 70.0, "hipCm": 96.0, "lengthCm": 105.0 },
                  "embellishments": [],
                  "pricingTier": "STANDARD"
                }
                """;
        mockMvc.perform(post("/api/commissions").contentType(MediaType.APPLICATION_JSON).content(badGarment))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_COMMISSION_REQUEST"));

        String badEmbellishment = """
                {
                  "clientName": "Elena Vance",
                  "garmentType": "DRESS",
                  "fabric": "Silk",
                  "measurements": { "bustCm": 88.0, "waistCm": 70.0, "hipCm": 96.0, "lengthCm": 105.0 },
                  "embellishments": ["NEON_LED"],
                  "pricingTier": "STANDARD"
                }
                """;
        mockMvc.perform(post("/api/commissions").contentType(MediaType.APPLICATION_JSON).content(badEmbellishment))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_COMMISSION_REQUEST"));

        String badMeasurement = """
                {
                  "clientName": "Elena Vance",
                  "garmentType": "DRESS",
                  "fabric": "Silk",
                  "measurements": { "bustCm": 88.0, "waistCm": 0, "hipCm": 96.0, "lengthCm": 105.0 },
                  "embellishments": [],
                  "pricingTier": "STANDARD"
                }
                """;
        mockMvc.perform(post("/api/commissions").contentType(MediaType.APPLICATION_JSON).content(badMeasurement))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_COMMISSION_REQUEST"));

        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void AC4_advanceValidStagesAndFireObservers() throws Exception {
        String id = createDressCommission();

        for (String nextStage : new String[]{"CUTTING", "SEWING", "FITTING", "COMPLETED"}) {
            mockMvc.perform(patch("/api/commissions/{id}/stage", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"targetStage\":\"" + nextStage + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.stage").value(nextStage));
        }

        assertThat(workbenchListener.getRecordedEvents()).hasSize(4);
        assertThat(clientAlertListener.getSentAlerts()).hasSize(4);
        assertThat(clientAlertListener.getSentAlerts())
                .anySatisfy(msg -> assertThat(msg).contains("FITTING"))
                .anySatisfy(msg -> assertThat(msg).contains("COMPLETED"));
    }

    @Test
    void AC5_rejectIllegalTransitionsAndUnknownCommission() throws Exception {
        String id = createDressCommission();

        mockMvc.perform(patch("/api/commissions/{id}/stage", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetStage\":\"COMPLETED\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ILLEGAL_STAGE_TRANSITION"));

        mockMvc.perform(get("/api/commissions/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stage").value("DRAFTED"));

        for (String nextStage : new String[]{"CUTTING", "SEWING", "FITTING"}) {
            mockMvc.perform(patch("/api/commissions/{id}/stage", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"targetStage\":\"" + nextStage + "\"}"))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(patch("/api/commissions/{id}/stage", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetStage\":\"CANCELLED\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ILLEGAL_STAGE_TRANSITION"));

        mockMvc.perform(get("/api/commissions/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stage").value("FITTING"));

        mockMvc.perform(get("/api/commissions/non-existent-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COMMISSION_NOT_FOUND"));
    }

    @Test
    void AC6_listCommissionsFilteredByStageNewestFirst() throws Exception {
        String id1 = createCustomCommission("Client One", "SKIRT", "STANDARD");
        Thread.sleep(10);
        String id2 = createCustomCommission("Client Two", "JACKET", "RUSH");
        Thread.sleep(10);
        String id3 = createCustomCommission("Client Three", "GOWN", "STANDARD");

        for (String id : new String[]{id1, id3}) {
            mockMvc.perform(patch("/api/commissions/{id}/stage", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"targetStage\":\"CUTTING\"}"))
                    .andExpect(status().isOk());
            mockMvc.perform(patch("/api/commissions/{id}/stage", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"targetStage\":\"SEWING\"}"))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(get("/api/commissions").param("stage", "SEWING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(id3))
                .andExpect(jsonPath("$[1].id").value(id1));
    }

    private String createCustomCommission(String client, String garmentType, String pricingTier) throws Exception {
        String payload = """
                {
                  "clientName": "%s",
                  "garmentType": "%s",
                  "fabric": "Wool",
                  "measurements": { "bustCm": 90.0, "waistCm": 72.0, "hipCm": 98.0, "lengthCm": 95.0 },
                  "embellishments": [],
                  "pricingTier": "%s"
                }
                """.formatted(client, garmentType, pricingTier);
        MvcResult result = mockMvc.perform(post("/api/commissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }
}
