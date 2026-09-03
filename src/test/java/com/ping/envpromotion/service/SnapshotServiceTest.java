package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Application;
import com.ping.envpromotion.model.Environment;
import com.ping.envpromotion.model.Snapshot;
import com.ping.envpromotion.repository.EnvironmentRepository;
import com.ping.envpromotion.repository.JsonEnvironmentRepository;
import com.ping.envpromotion.service.SnapshotServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SnapshotServiceTest {

    private SnapshotServiceImpl snapshotService;

    @BeforeEach
    void setUp() {
        snapshotService = new SnapshotServiceImpl(new JsonEnvironmentRepository(), new DeepCopyService());
    }

    @Test
    void snapshotReturnsCorrectEnvironmentId() {
        Snapshot snapshot = snapshotService.snapshot("env-dev");
        assertEquals("env-dev", snapshot.getEnvironmentId());
    }

    @Test
    void snapshotContainsAllApplications() {
        Snapshot snapshot = snapshotService.snapshot("env-dev");
        assertEquals(3, snapshot.getApplications().size());
    }

    @Test
    void snapshotContainsAllAuthenticationPolicies() {
        Snapshot snapshot = snapshotService.snapshot("env-dev");
        assertEquals(2, snapshot.getAuthenticationPolicies().size());
    }

    @Test
    void snapshotContainsAllConnections() {
        Snapshot snapshot = snapshotService.snapshot("env-dev");
        assertEquals(2, snapshot.getConnections().size());
    }

    @Test
    void snapshotContainsAllFlows() {
        Snapshot snapshot = snapshotService.snapshot("env-dev");
        assertEquals(2, snapshot.getFlows().size());
    }

    @Test
    void snapshotContainsEnvironmentVariables() {
        Snapshot snapshot = snapshotService.snapshot("env-dev");
        assertNotNull(snapshot.getVariables(), "Snapshot should include the environment's variables map");
        assertTrue(snapshot.getVariables().containsKey("authConnectorId"),
                "env-dev declares authConnectorId variable");
        assertEquals("pingOneAuth-dev-connector", snapshot.getVariables().get("authConnectorId"));
    }

    @Test
    void snapshotVariablesAreEnvironmentSpecific() {
        Snapshot dev  = snapshotService.snapshot("env-dev");
        Snapshot prod = snapshotService.snapshot("env-prod");
        assertNotEquals(dev.getVariables().get("authConnectorId"),
                prod.getVariables().get("authConnectorId"),
                "dev and prod should have different values for authConnectorId");
    }

    @Test
    void snapshotThrowsForUnknownEnvironment() {
        assertThrows(IllegalArgumentException.class,
                () -> snapshotService.snapshot("env-does-not-exist"));
    }

    @Test
    void snapshotIsCachedOnSubsequentCallsForSameEnvironment() {
        EnvironmentRepository mockRepository = mock(EnvironmentRepository.class);
        Environment env = new Environment();
        env.setApplications(List.of(new Application("app-1", "Test App", "WEB_APP", "OPENID_CONNECT")));
        env.setAuthenticationPolicies(List.of());
        env.setConnections(List.of());
        env.setFlows(List.of());
        env.setVariables(Map.of());

        when(mockRepository.exists("env-test")).thenReturn(true);
        when(mockRepository.findById("env-test")).thenReturn(env);

        SnapshotServiceImpl service = new SnapshotServiceImpl(mockRepository, new DeepCopyService());
        service.snapshot("env-test");
        service.snapshot("env-test");

        // The repository should be consulted only once for the same environment
        verify(mockRepository, times(1)).findById("env-test");
    }

    @Test
    void snapshotReturnsAnIndependentCopyOfTheCachedSnapshot() {
        Snapshot firstSnapshot = snapshotService.snapshot("env-dev");
        firstSnapshot.getVariables().put("authConnectorId", "changed");
        firstSnapshot.getApplications().getFirst().setName("Changed App");

        Snapshot secondSnapshot = snapshotService.snapshot("env-dev");

        assertNotSame(firstSnapshot, secondSnapshot);
        assertEquals("pingOneAuth-dev-connector", secondSnapshot.getVariables().get("authConnectorId"));
        assertNotEquals("Changed App", secondSnapshot.getApplications().getFirst().getName());
    }

    @Test
    void snapshotIsNotSharedBetweenDifferentEnvironments() {
        Snapshot devSnapshot  = snapshotService.snapshot("env-dev");
        Snapshot prodSnapshot = snapshotService.snapshot("env-prod");

        assertNotNull(devSnapshot);
        assertNotNull(prodSnapshot);
        assertEquals("env-dev",  devSnapshot.getEnvironmentId());
        assertEquals("env-prod", prodSnapshot.getEnvironmentId());
    }
}
