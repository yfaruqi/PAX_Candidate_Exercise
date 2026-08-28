package com.ping.envpromotion.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ping.envpromotion.model.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

@Repository
public class JsonEnvironmentRepository implements EnvironmentRepository {

    private final Map<String, Environment> environments;

    public JsonEnvironmentRepository() {
        this.environments = load();
    }

    private Map<String, Environment> load() {
        try {
            InputStream input = new ClassPathResource("/environments.json").getInputStream();
            EnvironmentsConfig config = new ObjectMapper().readValue(input, EnvironmentsConfig.class);
            return config.getEnvironments();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load environments.json", e);
        }
    }

    @Override
    public Environment findById(String environmentId) {
        return environments.get(environmentId);
    }

    @Override
    public boolean exists(String environmentId) {
        return environments.containsKey(environmentId);
    }

    static class EnvironmentsConfig {
        private Map<String, Environment> environments;
        public Map<String, Environment> getEnvironments() { return environments; }
        public void setEnvironments(Map<String, Environment> environments) { this.environments = environments; }
    }
}
