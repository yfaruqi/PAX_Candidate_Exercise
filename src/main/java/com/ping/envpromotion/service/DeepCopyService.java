package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Application;
import com.ping.envpromotion.model.AuthenticationPolicy;
import com.ping.envpromotion.model.Connection;
import com.ping.envpromotion.model.Flow;
import com.ping.envpromotion.model.Snapshot;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
public class DeepCopyService {

    public Snapshot copy(Snapshot snapshot) {
        Snapshot copy = new Snapshot();
        copy.setEnvironmentId(snapshot.getEnvironmentId());
        copy.setVariables(snapshot.getVariables() == null ? null : new HashMap<>(snapshot.getVariables()));
        copy.setApplications(copyApplications(snapshot.getApplications()));
        copy.setAuthenticationPolicies(copyAuthenticationPolicies(snapshot.getAuthenticationPolicies()));
        copy.setConnections(copyConnections(snapshot.getConnections()));
        copy.setFlows(copyFlows(snapshot.getFlows()));
        return copy;
    }

    public List<Application> copyApplications(List<Application> applications) {
        if (applications == null) {
            return null;
        }
        List<Application> copies = new ArrayList<>();
        for (Application application : applications) {
            copies.add(new Application(application.getId(), application.getName(), application.getType(), application.getProtocol()));
        }
        return copies;
    }

    public List<AuthenticationPolicy> copyAuthenticationPolicies(List<AuthenticationPolicy> authenticationPolicies) {
        if (authenticationPolicies == null) {
            return null;
        }
        List<AuthenticationPolicy> copies = new ArrayList<>();
        for (AuthenticationPolicy policy : authenticationPolicies) {
            copies.add(new AuthenticationPolicy(policy.getId(), policy.getName(), policy.getApplicationIds()));
        }
        return copies;
    }

    public List<Connection> copyConnections(List<Connection> connections) {
        if (connections == null) {
            return null;
        }
        List<Connection> copies = new ArrayList<>();
        for (Connection connection : connections) {
            copies.add(new Connection(connection.getId(), connection.getName(), connection.getConnectorId()));
        }
        return copies;
    }

    public List<Flow> copyFlows(List<Flow> flows) {
        if (flows == null) {
            return null;
        }
        List<Flow> copies = new ArrayList<>();
        for (Flow flow : flows) {
            copies.add(new Flow(flow.getId(), flow.getName(), flow.getConnectionIds()));
        }
        return copies;
    }
}
