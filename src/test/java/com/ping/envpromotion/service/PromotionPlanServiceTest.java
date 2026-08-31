package com.ping.envpromotion.service;

import com.ping.envpromotion.model.*;
import com.ping.envpromotion.repository.JsonEnvironmentRepository;
import com.ping.envpromotion.service.*;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PromotionPlanServiceTest {

    // ---------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------

    private static Snapshot snapshot(String envId,
                                     List<Application> apps,
                                     List<AuthenticationPolicy> policies,
                                     List<Connection> connections,
                                     List<Flow> flows) {
        Snapshot s = new Snapshot();
        s.setEnvironmentId(envId);
        s.setApplications(apps);
        s.setAuthenticationPolicies(policies);
        s.setConnections(connections);
        s.setFlows(flows);
        s.setVariables(new HashMap<>());
        return s;
    }

    /**
     * Creates a service with a mocked SnapshotService and pass-through stubs for the
     * new services. Use this helper for tests that focus on basic diff / ordering logic
     * where variable substitution and similarity scoring are not the subject under test.
     */
    private static PromotionPlanServiceImpl serviceWith(Snapshot source, Snapshot target) {
        SnapshotService mockSnapshot = mock(SnapshotService.class);
        when(mockSnapshot.snapshot("source")).thenReturn(source);
        when(mockSnapshot.snapshot("target")).thenReturn(target);

        // Pass-through: entities have no variable placeholders in basic diff tests
        VariableSubstitutionService mockVarSub = mock(VariableSubstitutionService.class);
        when(mockVarSub.resolve(any(Application.class),          anyMap())).thenAnswer(inv -> inv.getArgument(0));
        when(mockVarSub.resolve(any(Connection.class),           anyMap())).thenAnswer(inv -> inv.getArgument(0));
        when(mockVarSub.resolve(any(AuthenticationPolicy.class), anyMap())).thenAnswer(inv -> inv.getArgument(0));
        when(mockVarSub.resolve(any(Flow.class),                 anyMap())).thenAnswer(inv -> inv.getArgument(0));

        EntitySimilarityScorer mockScorer = mock(EntitySimilarityScorer.class);
        when(mockScorer.score(any(Application.class),          any(Application.class))).thenReturn(0.5);
        when(mockScorer.score(any(Connection.class),           any(Connection.class))).thenReturn(0.5);
        when(mockScorer.score(any(AuthenticationPolicy.class), any(AuthenticationPolicy.class))).thenReturn(0.5);
        when(mockScorer.score(any(Flow.class),                 any(Flow.class))).thenReturn(0.5);

        return new PromotionPlanServiceImpl(mockSnapshot, mockVarSub, mockScorer);
    }

    /**
     * Creates a service backed by real implementations of all three services.
     * Use this helper for tests that exercise variable substitution or similarity scoring.
     */
    private static PromotionPlanServiceImpl realServiceWith(Snapshot source, Snapshot target) {
        SnapshotService mockSnapshot = mock(SnapshotService.class);
        when(mockSnapshot.snapshot("source")).thenReturn(source);
        when(mockSnapshot.snapshot("target")).thenReturn(target);
        return new PromotionPlanServiceImpl(mockSnapshot,
                new VariableSubstitutionServiceImpl(),
                new EntitySimilarityScorerImpl());
    }

    private static int indexOfOperation(PromotionPlan plan, OperationType op, EntityType type, String id) {
        List<PromotionOperation> ops = plan.getOperations();
        for (int i = 0; i < ops.size(); i++) {
            PromotionOperation o = ops.get(i);
            if (o.getOperationType() == op && o.getEntityType() == type && o.getEntityId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean containsOperation(PromotionPlan plan, OperationType op, EntityType type, String id) {
        return indexOfOperation(plan, op, type, id) >= 0;
    }

    // ---------------------------------------------------------------------------
    // Diff correctness — Applications
    // ---------------------------------------------------------------------------

    @Test
    void createOperationIsProducedForApplicationPresentOnlyInSource() {
        Application newApp = new Application("app-new", "New App", "WEB_APP", "OPENID_CONNECT");

        Snapshot source = snapshot("source", List.of(newApp), List.of(), List.of(), List.of());
        Snapshot target = snapshot("target", List.of(),       List.of(), List.of(), List.of());

        PromotionPlan plan = serviceWith(source, target).buildPromotionPlan("source", "target");

        assertTrue(containsOperation(plan, OperationType.CREATE, EntityType.APPLICATION, "app-new"),
                "Expected a CREATE operation for app-new");
    }

    @Test
    void updateOperationIsProducedForApplicationPresentInBothWithDifferentConfiguration() {
        Application sourceApp = new Application("app-1", "App", "WEB_APP", "OPENID_CONNECT");
        Application targetApp = new Application("app-1", "App", "WEB_APP", "SAML"); // protocol differs

        Snapshot source = snapshot("source", List.of(sourceApp), List.of(), List.of(), List.of());
        Snapshot target = snapshot("target", List.of(targetApp), List.of(), List.of(), List.of());

        PromotionPlan plan = serviceWith(source, target).buildPromotionPlan("source", "target");

        assertTrue(containsOperation(plan, OperationType.UPDATE, EntityType.APPLICATION, "app-1"),
                "Expected an UPDATE operation for app-1");
    }

    @Test
    void deleteOperationIsProducedForApplicationPresentOnlyInTarget() {
        Application staleApp = new Application("app-old", "Old App", "WEB_APP", "SAML");

        Snapshot source = snapshot("source", List.of(),         List.of(), List.of(), List.of());
        Snapshot target = snapshot("target", List.of(staleApp), List.of(), List.of(), List.of());

        PromotionPlan plan = serviceWith(source, target).buildPromotionPlan("source", "target");

        assertTrue(containsOperation(plan, OperationType.DELETE, EntityType.APPLICATION, "app-old"),
                "Expected a DELETE operation for app-old");
    }

    @Test
    void noOperationIsProducedForApplicationIdenticalInBoth() {
        Application same = new Application("app-1", "App", "WEB_APP", "OPENID_CONNECT");

        Snapshot source = snapshot("source", List.of(same), List.of(), List.of(), List.of());
        Snapshot target = snapshot("target", List.of(same), List.of(), List.of(), List.of());

        PromotionPlan plan = serviceWith(source, target).buildPromotionPlan("source", "target");

        assertFalse(containsOperation(plan, OperationType.CREATE, EntityType.APPLICATION, "app-1"));
        assertFalse(containsOperation(plan, OperationType.UPDATE, EntityType.APPLICATION, "app-1"));
        assertFalse(containsOperation(plan, OperationType.DELETE, EntityType.APPLICATION, "app-1"));
    }

    // ---------------------------------------------------------------------------
    // Diff correctness — other entity types
    // ---------------------------------------------------------------------------

    @Test
    void createOperationIsProducedForConnectionPresentOnlyInSource() {
        Connection newConn = new Connection("conn-new", "New Connector", "newConnector");

        Snapshot source = snapshot("source", List.of(), List.of(), List.of(newConn), List.of());
        Snapshot target = snapshot("target", List.of(), List.of(), List.of(),         List.of());

        PromotionPlan plan = serviceWith(source, target).buildPromotionPlan("source", "target");

        assertTrue(containsOperation(plan, OperationType.CREATE, EntityType.CONNECTION, "conn-new"));
    }

    @Test
    void createOperationIsProducedForFlowPresentOnlyInSource() {
        Flow newFlow = new Flow("flow-new", "New Flow", List.of("conn-1"));

        Snapshot source = snapshot("source", List.of(), List.of(), List.of(), List.of(newFlow));
        Snapshot target = snapshot("target", List.of(), List.of(), List.of(), List.of());

        PromotionPlan plan = serviceWith(source, target).buildPromotionPlan("source", "target");

        assertTrue(containsOperation(plan, OperationType.CREATE, EntityType.FLOW, "flow-new"));
    }

    @Test
    void createOperationIsProducedForPolicyPresentOnlyInSource() {
        AuthenticationPolicy newPolicy = new AuthenticationPolicy("policy-new", "New Policy", List.of("app-1"));

        Snapshot source = snapshot("source", List.of(), List.of(newPolicy), List.of(), List.of());
        Snapshot target = snapshot("target", List.of(), List.of(),           List.of(), List.of());

        PromotionPlan plan = serviceWith(source, target).buildPromotionPlan("source", "target");

        assertTrue(containsOperation(plan, OperationType.CREATE, EntityType.AUTHENTICATION_POLICY, "policy-new"));
    }

    // ---------------------------------------------------------------------------
    // Dependency ordering — CREATE/UPDATE
    // ---------------------------------------------------------------------------

    @Test
    void applicationIsCreatedBeforeDependentAuthenticationPolicy() {
        Application newApp    = new Application("app-new", "New App", "WEB_APP", "OPENID_CONNECT");
        AuthenticationPolicy newPolicy = new AuthenticationPolicy("policy-new", "New Policy", List.of("app-new"));

        Snapshot source = snapshot("source", List.of(newApp), List.of(newPolicy), List.of(), List.of());
        Snapshot target = snapshot("target", List.of(),       List.of(),           List.of(), List.of());

        PromotionPlan plan = serviceWith(source, target).buildPromotionPlan("source", "target");

        int appIdx    = indexOfOperation(plan, OperationType.CREATE, EntityType.APPLICATION,           "app-new");
        int policyIdx = indexOfOperation(plan, OperationType.CREATE, EntityType.AUTHENTICATION_POLICY, "policy-new");

        assertTrue(appIdx    >= 0, "Expected CREATE for app-new");
        assertTrue(policyIdx >= 0, "Expected CREATE for policy-new");
        assertTrue(appIdx < policyIdx,
                "CREATE APPLICATION app-new (index " + appIdx + ") must precede "
                + "CREATE AUTHENTICATION_POLICY policy-new (index " + policyIdx + ")");
    }

    @Test
    void connectionIsCreatedBeforeDependentFlow() {
        Connection newConn = new Connection("conn-new", "New Conn", "newConnector");
        Flow newFlow       = new Flow("flow-new", "New Flow", List.of("conn-new"));

        Snapshot source = snapshot("source", List.of(), List.of(), List.of(newConn), List.of(newFlow));
        Snapshot target = snapshot("target", List.of(), List.of(), List.of(),         List.of());

        PromotionPlan plan = serviceWith(source, target).buildPromotionPlan("source", "target");

        int connIdx = indexOfOperation(plan, OperationType.CREATE, EntityType.CONNECTION, "conn-new");
        int flowIdx = indexOfOperation(plan, OperationType.CREATE, EntityType.FLOW,       "flow-new");

        assertTrue(connIdx >= 0, "Expected CREATE for conn-new");
        assertTrue(flowIdx >= 0, "Expected CREATE for flow-new");
        assertTrue(connIdx < flowIdx,
                "CREATE CONNECTION conn-new (index " + connIdx + ") must precede "
                + "CREATE FLOW flow-new (index " + flowIdx + ")");
    }

    // ---------------------------------------------------------------------------
    // Dependency ordering — DELETE (reverse order)
    // ---------------------------------------------------------------------------

    @Test
    void dependentPolicyIsDeletedBeforeApplication() {
        Application staleApp         = new Application("app-old", "Old App", "WEB_APP", "SAML");
        AuthenticationPolicy stalePolicy = new AuthenticationPolicy("policy-old", "Old Policy", List.of("app-old"));

        Snapshot source = snapshot("source", List.of(),         List.of(),             List.of(), List.of());
        Snapshot target = snapshot("target", List.of(staleApp), List.of(stalePolicy),  List.of(), List.of());

        PromotionPlan plan = serviceWith(source, target).buildPromotionPlan("source", "target");

        int policyIdx = indexOfOperation(plan, OperationType.DELETE, EntityType.AUTHENTICATION_POLICY, "policy-old");
        int appIdx    = indexOfOperation(plan, OperationType.DELETE, EntityType.APPLICATION,           "app-old");

        assertTrue(policyIdx >= 0, "Expected DELETE for policy-old");
        assertTrue(appIdx    >= 0, "Expected DELETE for app-old");
        assertTrue(policyIdx < appIdx,
                "DELETE AUTHENTICATION_POLICY policy-old (index " + policyIdx + ") must precede "
                + "DELETE APPLICATION app-old (index " + appIdx + ")");
    }

    @Test
    void dependentFlowIsDeletedBeforeConnection() {
        Connection staleConn = new Connection("conn-old", "Old Conn", "oldConnector");
        Flow staleFlow       = new Flow("flow-old", "Old Flow", List.of("conn-old"));

        Snapshot source = snapshot("source", List.of(), List.of(), List.of(),          List.of());
        Snapshot target = snapshot("target", List.of(), List.of(), List.of(staleConn), List.of(staleFlow));

        PromotionPlan plan = serviceWith(source, target).buildPromotionPlan("source", "target");

        int flowIdx = indexOfOperation(plan, OperationType.DELETE, EntityType.FLOW,       "flow-old");
        int connIdx = indexOfOperation(plan, OperationType.DELETE, EntityType.CONNECTION, "conn-old");

        assertTrue(flowIdx >= 0, "Expected DELETE for flow-old");
        assertTrue(connIdx >= 0, "Expected DELETE for conn-old");
        assertTrue(flowIdx < connIdx,
                "DELETE FLOW flow-old (index " + flowIdx + ") must precede "
                + "DELETE CONNECTION conn-old (index " + connIdx + ")");
    }

    // ---------------------------------------------------------------------------
    // Similarity scores on UPDATE operations
    // ---------------------------------------------------------------------------

    @Test
    void updateOperationIncludesSimilarityScore() {
        Application sourceApp = new Application("app-1", "Portal", "WEB_APP", "OPENID_CONNECT");
        Application targetApp = new Application("app-1", "Portal", "WEB_APP", "SAML"); // protocol differs

        Snapshot source = snapshot("source", List.of(sourceApp), List.of(), List.of(), List.of());
        Snapshot target = snapshot("target", List.of(targetApp), List.of(), List.of(), List.of());

        PromotionPlan plan = realServiceWith(source, target).buildPromotionPlan("source", "target");

        PromotionOperation op = plan.getOperations().stream()
                .filter(o -> o.getOperationType() == OperationType.UPDATE && o.getEntityId().equals("app-1"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected UPDATE for app-1"));

        assertNotNull(op.getSimilarityScore(), "UPDATE operation must carry a similarity score");
        assertTrue(op.getSimilarityScore() > 0.0 && op.getSimilarityScore() < 1.0,
                "Score should be strictly between 0 and 1 for a partially matching entity, was "
                + op.getSimilarityScore());
    }

    @Test
    void updateOperationSimilarityScoreReflectsWeightedAttributes() {
        // Changing only protocol (weight 1): score should be higher than changing name (weight 3)
        Application base = new Application("app-1", "Portal", "WEB_APP", "OPENID_CONNECT");

        Application onlyProtocolChanged = new Application("app-1", "Portal",    "WEB_APP", "SAML");
        Application onlyNameChanged     = new Application("app-1", "NewPortal", "WEB_APP", "OPENID_CONNECT");

        Snapshot sourceA = snapshot("source", List.of(base),                List.of(), List.of(), List.of());
        Snapshot targetA = snapshot("target", List.of(onlyProtocolChanged), List.of(), List.of(), List.of());

        Snapshot sourceB = snapshot("source", List.of(base),            List.of(), List.of(), List.of());
        Snapshot targetB = snapshot("target", List.of(onlyNameChanged), List.of(), List.of(), List.of());

        PromotionPlan planA = realServiceWith(sourceA, targetA).buildPromotionPlan("source", "target");
        PromotionPlan planB = realServiceWith(sourceB, targetB).buildPromotionPlan("source", "target");

        double scoreProtocolChange = planA.getOperations().stream()
                .filter(o -> o.getOperationType() == OperationType.UPDATE)
                .mapToDouble(PromotionOperation::getSimilarityScore).findFirst().orElseThrow();

        double scoreNameChange = planB.getOperations().stream()
                .filter(o -> o.getOperationType() == OperationType.UPDATE)
                .mapToDouble(PromotionOperation::getSimilarityScore).findFirst().orElseThrow();

        assertTrue(scoreProtocolChange > scoreNameChange,
                "Changing only protocol (weight 1) should produce a higher similarity score "
                + "than changing only name (weight 3). "
                + "scoreProtocolChange=" + scoreProtocolChange
                + ", scoreNameChange=" + scoreNameChange);
    }

    @Test
    void createOperationHasNullSimilarityScore() {
        Application newApp = new Application("app-new", "New App", "WEB_APP", "OPENID_CONNECT");

        Snapshot source = snapshot("source", List.of(newApp), List.of(), List.of(), List.of());
        Snapshot target = snapshot("target", List.of(),       List.of(), List.of(), List.of());

        PromotionPlan plan = realServiceWith(source, target).buildPromotionPlan("source", "target");

        PromotionOperation op = plan.getOperations().stream()
                .filter(o -> o.getEntityId().equals("app-new"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected CREATE for app-new"));

        assertNull(op.getSimilarityScore(), "CREATE operation must have null similarityScore");
    }

    @Test
    void deleteOperationHasNullSimilarityScore() {
        Application staleApp = new Application("app-old", "Old App", "WEB_APP", "SAML");

        Snapshot source = snapshot("source", List.of(),         List.of(), List.of(), List.of());
        Snapshot target = snapshot("target", List.of(staleApp), List.of(), List.of(), List.of());

        PromotionPlan plan = realServiceWith(source, target).buildPromotionPlan("source", "target");

        PromotionOperation op = plan.getOperations().stream()
                .filter(o -> o.getEntityId().equals("app-old"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Expected DELETE for app-old"));

        assertNull(op.getSimilarityScore(), "DELETE operation must have null similarityScore");
    }

    // ---------------------------------------------------------------------------
    // Variable substitution in promotion plan
    // ---------------------------------------------------------------------------

    @Test
    void variableResolutionPreventsSpuriousUpdateWhenSourceResolvesToTargetValue() {
        // conn-1 in source uses ${connectorRef}; with target variables resolved it
        // becomes "prod-connector" — identical to the target entity.  No UPDATE should be generated.
        Map<String, String> targetVars = Map.of("connectorRef", "prod-connector");
        Map<String, String> sourceVars = Map.of("connectorRef", "dev-connector");

        Connection sourceConn = new Connection("conn-1", "PingOne Auth", "${connectorRef}");
        Connection targetConn = new Connection("conn-1", "PingOne Auth", "prod-connector");

        Snapshot source = snapshot("source", List.of(), List.of(), List.of(sourceConn), List.of());
        Snapshot target = snapshot("target", List.of(), List.of(), List.of(targetConn), List.of());
        source.setVariables(sourceVars);
        target.setVariables(targetVars);

        PromotionPlan plan = realServiceWith(source, target).buildPromotionPlan("source", "target");

        assertFalse(containsOperation(plan, OperationType.UPDATE, EntityType.CONNECTION, "conn-1"),
                "conn-1 should NOT be updated: ${connectorRef} resolves to target's concrete value");
        assertEquals(0, plan.getOperations().size(),
                "No operations expected when resolved source matches target exactly");
    }

    @Test
    void variableResolutionStillProducesUpdateWhenValuesReallyDiffer() {
        // Even with variable resolution, if the resolved value differs from the target the
        // UPDATE must still be generated.
        Map<String, String> targetVars = Map.of("connectorRef", "prod-connector");

        Connection sourceConn = new Connection("conn-1", "PingOne Auth", "${connectorRef}");
        // Target has a different concrete value that does NOT match the resolved source
        Connection targetConn = new Connection("conn-1", "PingOne Auth", "completely-different-connector");

        Snapshot source = snapshot("source", List.of(), List.of(), List.of(sourceConn), List.of());
        Snapshot target = snapshot("target", List.of(), List.of(), List.of(targetConn), List.of());
        source.setVariables(new HashMap<>());
        target.setVariables(targetVars);

        PromotionPlan plan = realServiceWith(source, target).buildPromotionPlan("source", "target");

        assertTrue(containsOperation(plan, OperationType.UPDATE, EntityType.CONNECTION, "conn-1"),
                "UPDATE must be generated when resolved source value differs from target");
    }

    // ---------------------------------------------------------------------------
    // End-to-end: env-dev → env-prod using the full JSON dataset
    // ---------------------------------------------------------------------------

    @Test
    void fullPromotionPlanFromDevToProdHasCorrectOperationCount() {
        // env-dev defines conn-1 with connectorId: "${authConnectorId}". When resolved
        // with env-prod's variables (authConnectorId=pingOneAuth-prod-connector) the value
        // matches env-prod's conn-1 exactly — so no UPDATE is generated for conn-1.
        //
        //   CREATE: app-3, conn-2, policy-2, flow-2          = 4 creates
        //   UPDATE: app-2 (protocol), policy-1 (appIds)      = 2 updates
        //   DELETE: app-4, policy-3, policy-4, flow-3        = 4 deletes
        //   Total: 10 operations
        JsonEnvironmentRepository repo       = new JsonEnvironmentRepository();
        SnapshotServiceImpl        snapshotSvc = new SnapshotServiceImpl(repo, new DeepCopyService());
        PromotionPlanServiceImpl    service   = new PromotionPlanServiceImpl(snapshotSvc,
                new VariableSubstitutionServiceImpl(),
                new EntitySimilarityScorerImpl());

        PromotionPlan plan = service.buildPromotionPlan("env-dev", "env-prod");

        assertEquals(10, plan.getOperations().size(),
                "Expected 10 operations for env-dev → env-prod. Actual: " + plan.getOperations());
    }

    @Test
    void fullPromotionPlanFromDevToProdRespectsApplicationBeforePolicyOrdering() {
        JsonEnvironmentRepository repo       = new JsonEnvironmentRepository();
        SnapshotServiceImpl        snapshotSvc = new SnapshotServiceImpl(repo, new DeepCopyService());
        PromotionPlanServiceImpl    service   = new PromotionPlanServiceImpl(snapshotSvc,
                new VariableSubstitutionServiceImpl(),
                new EntitySimilarityScorerImpl());

        PromotionPlan plan = service.buildPromotionPlan("env-dev", "env-prod");

        // app-3 must be created before policy-2 (which depends on app-3)
        int appIdx    = indexOfOperation(plan, OperationType.CREATE, EntityType.APPLICATION,           "app-3");
        int policyIdx = indexOfOperation(plan, OperationType.CREATE, EntityType.AUTHENTICATION_POLICY, "policy-2");

        assertTrue(appIdx    >= 0, "Expected CREATE for app-3");
        assertTrue(policyIdx >= 0, "Expected CREATE for policy-2");
        assertTrue(appIdx < policyIdx,
                "CREATE APPLICATION app-3 must precede CREATE AUTHENTICATION_POLICY policy-2");
    }

    @Test
    void fullPromotionPlanFromDevToProdRespectsDeleteOrdering() {
        JsonEnvironmentRepository repo       = new JsonEnvironmentRepository();
        SnapshotServiceImpl        snapshotSvc = new SnapshotServiceImpl(repo, new DeepCopyService());
        PromotionPlanServiceImpl    service   = new PromotionPlanServiceImpl(snapshotSvc,
                new VariableSubstitutionServiceImpl(),
                new EntitySimilarityScorerImpl());

        PromotionPlan plan = service.buildPromotionPlan("env-dev", "env-prod");

        // policy-4 (references app-4) must be deleted before app-4
        int policyIdx = indexOfOperation(plan, OperationType.DELETE, EntityType.AUTHENTICATION_POLICY, "policy-4");
        int appIdx    = indexOfOperation(plan, OperationType.DELETE, EntityType.APPLICATION,           "app-4");

        assertTrue(policyIdx >= 0, "Expected DELETE for policy-4");
        assertTrue(appIdx    >= 0, "Expected DELETE for app-4");
        assertTrue(policyIdx < appIdx,
                "DELETE AUTHENTICATION_POLICY policy-4 must precede DELETE APPLICATION app-4");
    }

    @Test
    void fullPromotionPlanUpdateOperationsCarrySimilarityScores() {
        JsonEnvironmentRepository repo       = new JsonEnvironmentRepository();
        SnapshotServiceImpl        snapshotSvc = new SnapshotServiceImpl(repo, new DeepCopyService());
        PromotionPlanServiceImpl    service   = new PromotionPlanServiceImpl(snapshotSvc,
                new VariableSubstitutionServiceImpl(),
                new EntitySimilarityScorerImpl());

        PromotionPlan plan = service.buildPromotionPlan("env-dev", "env-prod");

        plan.getOperations().stream()
                .filter(o -> o.getOperationType() == OperationType.UPDATE)
                .forEach(o -> assertNotNull(o.getSimilarityScore(),
                        "Every UPDATE operation must carry a similarity score: " + o));
    }

    @Test
    void fullPromotionPlanConnOneIsNotUpdatedDueToVariableResolution() {
        // conn-1 in env-dev uses ${authConnectorId}; when resolved with env-prod's variables
        // it becomes "pingOneAuth-prod-connector" — the same value env-prod already has.
        JsonEnvironmentRepository repo       = new JsonEnvironmentRepository();
        SnapshotServiceImpl        snapshotSvc = new SnapshotServiceImpl(repo, new DeepCopyService());
        PromotionPlanServiceImpl    service   = new PromotionPlanServiceImpl(snapshotSvc,
                new VariableSubstitutionServiceImpl(),
                new EntitySimilarityScorerImpl());

        PromotionPlan plan = service.buildPromotionPlan("env-dev", "env-prod");

        assertFalse(containsOperation(plan, OperationType.UPDATE, EntityType.CONNECTION, "conn-1"),
                "conn-1 must not be updated: ${authConnectorId} in dev resolves to prod's concrete value");
    }
}
