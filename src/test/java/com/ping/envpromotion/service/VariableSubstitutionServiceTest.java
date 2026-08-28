package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Application;
import com.ping.envpromotion.model.AuthenticationPolicy;
import com.ping.envpromotion.model.Connection;
import com.ping.envpromotion.model.Flow;
import com.ping.envpromotion.service.VariableSubstitutionServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class VariableSubstitutionServiceTest {

    private final VariableSubstitutionServiceImpl service = new VariableSubstitutionServiceImpl();

    // ---------------------------------------------------------------------------
    // Connection
    // ---------------------------------------------------------------------------

    @Test
    void resolvesConnectorIdVariableInConnection() {
        Connection conn = new Connection("conn-1", "PingOne Auth", "${authConnectorId}");
        Map<String, String> vars = Map.of("authConnectorId", "pingOneAuth-prod-connector");

        Connection resolved = service.resolve(conn, vars);

        assertEquals("pingOneAuth-prod-connector", resolved.getConnectorId());
    }

    @Test
    void resolvesNameVariableInConnection() {
        Connection conn = new Connection("conn-1", "${connName}", "googleConnector");
        Map<String, String> vars = Map.of("connName", "Google OAuth Prod");

        Connection resolved = service.resolve(conn, vars);

        assertEquals("Google OAuth Prod", resolved.getName());
    }

    @Test
    void leavesLiteralConnectorIdUnchanged() {
        Connection conn = new Connection("conn-1", "Google OAuth", "googleConnector");

        Connection resolved = service.resolve(conn, Map.of());

        assertEquals("googleConnector", resolved.getConnectorId());
    }

    @Test
    void leavesUnknownVariableReferenceUnchanged() {
        Connection conn = new Connection("conn-1", "Auth", "${undefinedVar}");
        Map<String, String> vars = Map.of("otherVar", "someValue");

        Connection resolved = service.resolve(conn, vars);

        assertEquals("${undefinedVar}", resolved.getConnectorId(),
                "Placeholder with no matching key should remain unchanged");
    }

    @Test
    void doesNotMutateOriginalConnection() {
        Connection original = new Connection("conn-1", "Auth", "${authConnectorId}");
        Map<String, String> vars = Map.of("authConnectorId", "prod-connector");

        service.resolve(original, vars);

        assertEquals("${authConnectorId}", original.getConnectorId(),
                "resolve() must not modify the original entity");
    }

    @Test
    void connectionIdIsNeverSubstituted() {
        // Entity IDs are primary keys and must never be substituted even if they
        // happen to look like a placeholder.
        Connection conn = new Connection("${someId}", "Auth", "connector");

        Connection resolved = service.resolve(conn, Map.of("someId", "conn-replaced"));

        assertEquals("${someId}", resolved.getId(),
                "ID field must not be subject to variable substitution");
    }

    // ---------------------------------------------------------------------------
    // Application
    // ---------------------------------------------------------------------------

    @Test
    void resolvesProtocolVariableInApplication() {
        Application app = new Application("app-1", "Mobile App", "NATIVE_APP", "${appProtocol}");
        Map<String, String> vars = Map.of("appProtocol", "SAML");

        Application resolved = service.resolve(app, vars);

        assertEquals("SAML", resolved.getProtocol());
    }

    @Test
    void resolvesMultipleVariablesInSingleApplication() {
        Application app = new Application("app-1", "${appName}", "${appType}", "${appProtocol}");
        Map<String, String> vars = Map.of(
                "appName",     "Prod Portal",
                "appType",     "WEB_APP",
                "appProtocol", "OPENID_CONNECT"
        );

        Application resolved = service.resolve(app, vars);

        assertEquals("Prod Portal",      resolved.getName());
        assertEquals("WEB_APP",          resolved.getType());
        assertEquals("OPENID_CONNECT",   resolved.getProtocol());
    }

    @Test
    void applicationIdIsNeverSubstituted() {
        Application app = new Application("${appId}", "Portal", "WEB_APP", "OPENID_CONNECT");

        Application resolved = service.resolve(app, Map.of("appId", "app-replaced"));

        assertEquals("${appId}", resolved.getId());
    }

    // ---------------------------------------------------------------------------
    // AuthenticationPolicy
    // ---------------------------------------------------------------------------

    @Test
    void resolvesNameVariableInAuthenticationPolicy() {
        AuthenticationPolicy policy = new AuthenticationPolicy("policy-1", "${policyName}", List.of("app-1"));
        Map<String, String> vars = Map.of("policyName", "Prod Standard Login");

        AuthenticationPolicy resolved = service.resolve(policy, vars);

        assertEquals("Prod Standard Login", resolved.getName());
    }

    @Test
    void applicationIdsAreNotSubstituted() {
        // applicationIds are entity references — they are always concrete IDs, not variables.
        AuthenticationPolicy policy = new AuthenticationPolicy("policy-1", "Login", List.of("${appRef}"));
        Map<String, String> vars = Map.of("appRef", "app-999");

        AuthenticationPolicy resolved = service.resolve(policy, vars);

        assertEquals(List.of("${appRef}"), resolved.getApplicationIds(),
                "applicationIds must not be subject to variable substitution");
    }

    // ---------------------------------------------------------------------------
    // Flow
    // ---------------------------------------------------------------------------

    @Test
    void resolvesNameVariableInFlow() {
        Flow flow = new Flow("flow-1", "${flowName}", List.of("conn-1"));
        Map<String, String> vars = Map.of("flowName", "Prod Login Flow");

        Flow resolved = service.resolve(flow, vars);

        assertEquals("Prod Login Flow", resolved.getName());
    }

    @Test
    void connectionIdsAreNotSubstituted() {
        // connectionIds are entity references — they are always concrete IDs, not variables.
        Flow flow = new Flow("flow-1", "Login Flow", List.of("${connRef}"));
        Map<String, String> vars = Map.of("connRef", "conn-999");

        Flow resolved = service.resolve(flow, vars);

        assertEquals(List.of("${connRef}"), resolved.getConnectionIds(),
                "connectionIds must not be subject to variable substitution");
    }

    // ---------------------------------------------------------------------------
    // Edge cases
    // ---------------------------------------------------------------------------

    @Test
    void emptyVariablesMapLeavesAllFieldsUnchanged() {
        Connection conn = new Connection("conn-1", "Auth", "someConnector");

        Connection resolved = service.resolve(conn, Map.of());

        assertEquals("conn-1",        resolved.getId());
        assertEquals("Auth",          resolved.getName());
        assertEquals("someConnector", resolved.getConnectorId());
    }
}
