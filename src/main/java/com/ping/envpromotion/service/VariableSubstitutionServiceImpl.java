package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Application;
import com.ping.envpromotion.model.AuthenticationPolicy;
import com.ping.envpromotion.model.Connection;
import com.ping.envpromotion.model.Flow;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class VariableSubstitutionServiceImpl implements VariableSubstitutionService {

    @Override
    public Application resolve(Application application, Map<String, String> variables) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public Connection resolve(Connection connection, Map<String, String> variables) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public AuthenticationPolicy resolve(AuthenticationPolicy policy, Map<String, String> variables) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public Flow resolve(Flow flow, Map<String, String> variables) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
