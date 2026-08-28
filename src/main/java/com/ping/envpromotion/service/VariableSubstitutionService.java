package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Application;
import com.ping.envpromotion.model.AuthenticationPolicy;
import com.ping.envpromotion.model.Connection;
import com.ping.envpromotion.model.Flow;

import java.util.Map;

/**
 * Resolves {@code ${variableName}} placeholders in entity string fields by substituting
 * values from a supplied variable map.
 *
 * <p>Entities may reference environment-specific values (e.g. connector IDs, URLs) via
 * placeholders rather than hardcoding them. By resolving the source entity's placeholders
 * with the <em>target</em> environment's variables before comparing, the promotion engine
 * avoids generating spurious UPDATE operations for attributes that are logically the same
 * across environments but stored under different literal values.
 */
public interface VariableSubstitutionService {

    Application resolve(Application application, Map<String, String> variables);

    Connection resolve(Connection connection, Map<String, String> variables);

    AuthenticationPolicy resolve(AuthenticationPolicy policy, Map<String, String> variables);

    Flow resolve(Flow flow, Map<String, String> variables);
}
