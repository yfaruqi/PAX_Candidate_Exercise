package com.ping.envpromotion.controller;

import com.ping.envpromotion.controller.PromotionController;
import com.ping.envpromotion.model.PromotionPlan;
import com.ping.envpromotion.service.PromotionPlanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PromotionController.class)
class PromotionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PromotionPlanService promotionPlanService;

    @Test
    void promoteEndpointReturns200WithPlan() throws Exception {
        PromotionPlan plan = new PromotionPlan("env-dev", "env-prod", List.of());
        doReturn(plan).when(promotionPlanService).buildPromotionPlan(eq("env-dev"), eq("env-prod"));

        mockMvc.perform(post("/promote")
                        .content("{\"sourceEnvironmentId\":\"env-dev\",\"targetEnvironmentId\":\"env-prod\"}")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourceEnvironmentId").value("env-dev"))
                .andExpect(jsonPath("$.targetEnvironmentId").value("env-prod"));
    }
}
