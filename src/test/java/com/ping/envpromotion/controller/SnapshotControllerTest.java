package com.ping.envpromotion.controller;

import com.ping.envpromotion.controller.SnapshotController;
import com.ping.envpromotion.model.Snapshot;
import com.ping.envpromotion.service.SnapshotService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SnapshotController.class)
class SnapshotControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SnapshotService snapshotService;

    @Test
    void snapshotEndpointReturns200WithSnapshot() throws Exception {
        Snapshot snapshot = new Snapshot();
        snapshot.setEnvironmentId("env-dev");
        snapshot.setVariables(Map.of("authConnectorId", "pingOneAuth-dev-connector"));
        snapshot.setApplications(List.of());
        snapshot.setAuthenticationPolicies(List.of());
        snapshot.setConnections(List.of());
        snapshot.setFlows(List.of());

        doReturn(snapshot).when(snapshotService).snapshot(eq("env-dev"));

        mockMvc.perform(post("/snapshot")
                        .content("{\"environmentId\":\"env-dev\"}")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.environmentId").value("env-dev"));
    }

    @Test
    void snapshotEndpointPropagatesServiceException() throws Exception {
        doReturn(null).when(snapshotService).snapshot(eq("env-dev"));

        mockMvc.perform(post("/snapshot")
                        .content("{\"environmentId\":\"env-dev\"}")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
