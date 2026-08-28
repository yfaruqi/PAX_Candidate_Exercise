package com.ping.envpromotion.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Snapshot {

    private String environmentId;
    private Map<String, String> variables = new HashMap<>();
    private List<Application> applications;
    private List<AuthenticationPolicy> authenticationPolicies;
    private List<Connection> connections;
    private List<Flow> flows;

    public String getEnvironmentId() { return environmentId; }
    public void setEnvironmentId(String environmentId) { this.environmentId = environmentId; }

    public Map<String, String> getVariables() { return variables; }
    public void setVariables(Map<String, String> variables) { this.variables = variables; }

    public List<Application> getApplications() { return applications; }
    public void setApplications(List<Application> applications) { this.applications = applications; }

    public List<AuthenticationPolicy> getAuthenticationPolicies() { return authenticationPolicies; }
    public void setAuthenticationPolicies(List<AuthenticationPolicy> authenticationPolicies) {
        this.authenticationPolicies = authenticationPolicies;
    }

    public List<Connection> getConnections() { return connections; }
    public void setConnections(List<Connection> connections) { this.connections = connections; }

    public List<Flow> getFlows() { return flows; }
    public void setFlows(List<Flow> flows) { this.flows = flows; }
}
