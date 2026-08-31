package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Application;
import com.ping.envpromotion.model.AuthenticationPolicy;
import com.ping.envpromotion.model.Connection;
import com.ping.envpromotion.model.Flow;
import com.ping.envpromotion.service.EntitySimilarityScorerImpl;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EntitySimilarityScorerTest {

    private static final double DELTA = 1e-9;

    private final EntitySimilarityScorerImpl scorer = new EntitySimilarityScorerImpl();

    // ---------------------------------------------------------------------------
    // Application scoring  (weights: name=3, type=2, protocol=1 → total=6)
    // ---------------------------------------------------------------------------

    @Test
    void identicalApplicationsScoreOne() {
        Application a = new Application("app-1", "Portal", "WEB_APP", "OPENID_CONNECT");
        Application b = new Application("app-1", "Portal", "WEB_APP", "OPENID_CONNECT");

        assertEquals(1.0, scorer.score(a, b), DELTA);
    }

    @Test
    void applicationDifferingOnlyInProtocolScoresHighly() {
        // name(3) + type(2) match; protocol(1) differs → 5/6 ≈ 0.833
        Application source = new Application("app-1", "Portal", "WEB_APP", "OPENID_CONNECT");
        Application target = new Application("app-1", "Portal", "WEB_APP", "SAML");

        double score = scorer.score(source, target);

        assertEquals(5.0 / 6.0, score, DELTA,
                "Only protocol(1) differs; matched = name(3)+type(2) = 5, total = 6");
    }

    @Test
    void applicationDifferingOnlyInTypeScoresMedium() {
        // name(3) + protocol(1) match; type(2) differs → 4/6 ≈ 0.667
        Application source = new Application("app-1", "Portal", "WEB_APP",    "OPENID_CONNECT");
        Application target = new Application("app-1", "Portal", "NATIVE_APP", "OPENID_CONNECT");

        double score = scorer.score(source, target);

        assertEquals(4.0 / 6.0, score, DELTA,
                "Only type(2) differs; matched = name(3)+protocol(1) = 4, total = 6");
    }

    @Test
    void applicationDifferingOnlyInNameScoresLow() {
        // type(2) + protocol(1) match; name(3) differs → 3/6 = 0.5
        Application source = new Application("app-1", "Old Portal", "WEB_APP", "OPENID_CONNECT");
        Application target = new Application("app-1", "New Portal", "WEB_APP", "OPENID_CONNECT");

        double score = scorer.score(source, target);

        assertEquals(3.0 / 6.0, score, DELTA,
                "Only name(3) differs; matched = type(2)+protocol(1) = 3, total = 6");
    }

    @Test
    void applicationWithAllAttributesDifferentScoresZero() {
        Application source = new Application("app-1", "Portal A", "WEB_APP",    "OPENID_CONNECT");
        Application target = new Application("app-1", "Portal B", "NATIVE_APP", "SAML");

        assertEquals(0.0, scorer.score(source, target), DELTA);
    }

    @Test
    void applicationWithMatchingNullAttributesScoresOne() {
        // name(3), type(2), and protocol(1) are null on both entities → 6/6 = 1.0
        Application source = new Application("app-1", null, null, null);
        Application target = new Application("app-1", null, null, null);

        double score = scorer.score(source, target);

        assertEquals(1.0, score, DELTA,
                "Matching null attribute values should contribute their normal weights");
    }

    @Test
    void applicationNullAttributeDoesNotMatchConcreteValue() {
        // type(2) + protocol(1) match; name(3) is null only in source → 3/6 = 0.5
        Application source = new Application("app-1", null, "WEB_APP", "OPENID_CONNECT");
        Application target = new Application("app-1", "Portal", "WEB_APP", "OPENID_CONNECT");

        double score = scorer.score(source, target);

        assertEquals(3.0 / 6.0, score, DELTA,
                "A null attribute must not match a concrete attribute value");
    }

    @Test
    void nameHasHigherInfluenceThanProtocol() {
        // Changing name costs more than changing protocol
        Application base   = new Application("app-1", "Portal", "WEB_APP", "OPENID_CONNECT");
        Application sameName     = new Application("app-1", "Portal",    "WEB_APP", "SAML");  // only protocol changed
        Application differentName = new Application("app-1", "NewPortal", "WEB_APP", "OPENID_CONNECT"); // only name changed

        double scoreWithSameName      = scorer.score(base, sameName);
        double scoreWithDifferentName = scorer.score(base, differentName);

        assertTrue(scoreWithSameName > scoreWithDifferentName,
                "Keeping the name should yield a higher score than keeping the protocol, "
                + "because name has weight 3 vs protocol weight 1. "
                + "scoreWithSameName=" + scoreWithSameName
                + " scoreWithDifferentName=" + scoreWithDifferentName);
    }

    // ---------------------------------------------------------------------------
    // Connection scoring  (weights: name=3, connectorId=1 → total=4)
    // ---------------------------------------------------------------------------

    @Test
    void identicalConnectionScoresOne() {
        Connection a = new Connection("conn-1", "PingOne Auth", "pingOneAuthConnector");
        Connection b = new Connection("conn-1", "PingOne Auth", "pingOneAuthConnector");

        assertEquals(1.0, scorer.score(a, b), DELTA);
    }

    @Test
    void connectionDifferingOnlyInConnectorIdScoresHighBecauseNameMatches() {
        // name(3) matches; connectorId(1) differs → 3/4 = 0.75
        Connection source = new Connection("conn-1", "PingOne Auth", "pingOneAuth-dev-connector");
        Connection target = new Connection("conn-1", "PingOne Auth", "pingOneAuth-prod-connector");

        assertEquals(3.0 / 4.0, scorer.score(source, target), DELTA,
                "name(3) matches, connectorId(1) differs → 3/4");
    }

    @Test
    void connectionWithAllAttributesDifferentScoresZero() {
        Connection source = new Connection("conn-1", "Auth A", "connectorA");
        Connection target = new Connection("conn-1", "Auth B", "connectorB");

        assertEquals(0.0, scorer.score(source, target), DELTA);
    }

    @Test
    void connectionWithMatchingNullAttributesScoresOne() {
        // name(3) and connectorId(1) are null on both entities → 4/4 = 1.0
        Connection source = new Connection("conn-1", null, null);
        Connection target = new Connection("conn-1", null, null);

        double score = scorer.score(source, target);

        assertEquals(1.0, score, DELTA,
                "Matching null attribute values should contribute their normal weights");
    }

    // ---------------------------------------------------------------------------
    // AuthenticationPolicy scoring  (weights: name=3, applicationIds=1 → total=4)
    // ---------------------------------------------------------------------------

    @Test
    void identicalAuthenticationPolicyScoresOne() {
        AuthenticationPolicy a = new AuthenticationPolicy("policy-1", "Standard Login", List.of("app-1", "app-2"));
        AuthenticationPolicy b = new AuthenticationPolicy("policy-1", "Standard Login", List.of("app-1", "app-2"));

        assertEquals(1.0, scorer.score(a, b), DELTA);
    }

    @Test
    void policyDifferingOnlyInApplicationIdsScoresHighBecauseNameMatches() {
        // name(3) matches; applicationIds(1) differs → 3/4 = 0.75
        AuthenticationPolicy source = new AuthenticationPolicy("policy-1", "Standard Login", List.of("app-1", "app-2"));
        AuthenticationPolicy target = new AuthenticationPolicy("policy-1", "Standard Login", List.of("app-1"));

        assertEquals(3.0 / 4.0, scorer.score(source, target), DELTA);
    }

    @Test
    void policyWithMatchingNullFieldsScoresOne() {
        // name(3) and applicationIds(1) are null on both entities → 4/4 = 1.0
        AuthenticationPolicy source = new AuthenticationPolicy(null, null, Collections.emptyList());
        AuthenticationPolicy target = new AuthenticationPolicy(null, null, Collections.emptyList());

        assertEquals(1.0, scorer.score(source, target), DELTA,
                "Matching null attribute values should contribute their normal weights");
    }

    // ---------------------------------------------------------------------------
    // Flow scoring  (weights: name=3, connectionIds=1 → total=4)
    // ---------------------------------------------------------------------------

    @Test
    void identicalFlowScoresOne() {
        Flow a = new Flow("flow-1", "Standard Login Flow", List.of("conn-1"));
        Flow b = new Flow("flow-1", "Standard Login Flow", List.of("conn-1"));

        assertEquals(1.0, scorer.score(a, b), DELTA);
    }

    @Test
    void flowDifferingOnlyInConnectionIdsScoresHighBecauseNameMatches() {
        // name(3) matches; connectionIds(1) differs → 3/4 = 0.75
        Flow source = new Flow("flow-1", "Social Login Flow", List.of("conn-1", "conn-2"));
        Flow target = new Flow("flow-1", "Social Login Flow", List.of("conn-1"));

        assertEquals(3.0 / 4.0, scorer.score(source, target), DELTA);
    }

    @Test
    void flowWithMatchingNullFieldsScoresOne() {
        // name(3) and connectionIds(1) are null on both entities → 4/4 = 1.0
        Flow source = new Flow(null, null, Collections.emptyList());
        Flow target = new Flow(null, null, Collections.emptyList());

        assertEquals(1.0, scorer.score(source, target), DELTA,
                "Matching null attribute values should contribute their normal weights");
    }

    // ---------------------------------------------------------------------------
    // General properties
    // ---------------------------------------------------------------------------

    @Test
    void scoreIsAlwaysBetweenZeroAndOneForApplications() {
        Application[] apps = {
            new Application("app-1", "Portal",    "WEB_APP",    "OPENID_CONNECT"),
            new Application("app-1", "Dashboard", "NATIVE_APP", "SAML"),
            new Application("app-1", "Portal",    "NATIVE_APP", "SAML"),
        };
        for (Application a : apps) {
            for (Application b : apps) {
                double s = scorer.score(a, b);
                assertTrue(s >= 0.0 && s <= 1.0,
                        "Score must be in [0,1] but was " + s + " for " + a + " vs " + b);
            }
        }
    }
}
