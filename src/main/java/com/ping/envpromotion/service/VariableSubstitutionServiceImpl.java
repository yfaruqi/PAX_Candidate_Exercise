package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Application;
import com.ping.envpromotion.model.AuthenticationPolicy;
import com.ping.envpromotion.model.Connection;
import com.ping.envpromotion.model.Flow;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class VariableSubstitutionServiceImpl implements VariableSubstitutionService {

    private static final Pattern VARIABLE_PLACEHOLDER = Pattern.compile("\\$\\{([^}]+)}");

    @Override
    public Application resolve(Application application, Map<String, String> variables) {
        return new Application(
                application.getId(),
                resolveValue(application.getName(), variables),
                resolveValue(application.getType(), variables),
                resolveValue(application.getProtocol(), variables)
        );
    }

    @Override
    public Connection resolve(Connection connection, Map<String, String> variables) {
        return new Connection(
                connection.getId(),
                resolveValue(connection.getName(), variables),
                resolveValue(connection.getConnectorId(), variables)
        );
    }

    @Override
    public AuthenticationPolicy resolve(AuthenticationPolicy policy, Map<String, String> variables) {
        return new AuthenticationPolicy(
                policy.getId(),
                resolveValue(policy.getName(), variables),
                policy.getApplicationIds()
        );
    }

    @Override
    public Flow resolve(Flow flow, Map<String, String> variables) {
        return new Flow(
                flow.getId(),
                resolveValue(flow.getName(), variables),
                flow.getConnectionIds()
        );
    }

    /**
     * An environment can declare a variables map of key/value string pairs.
     * Entity string fields may contain ${variableName} placeholders that are resolved at
     * promotion time. This lets the same logical configuration exist across environments
     * while allowing environment-specific values (connector IDs, URLs, etc.) to differ.
     *
     * @param value, variables
     * @return resolved string if needed
     */
    private String resolveValue(String value, Map<String, String> variables) {
        if (value == null || variables == null || variables.isEmpty()) {
            return value;
        }

        Matcher matcher = VARIABLE_PLACEHOLDER.matcher(value);
        StringBuffer resolved = new StringBuffer();
        while (matcher.find()) {
            String replacement = variables.get(matcher.group(1));
            matcher.appendReplacement(resolved, Matcher.quoteReplacement(
                    replacement == null ? matcher.group() : replacement));
        }
        matcher.appendTail(resolved);
        return resolved.toString();
    }
}
