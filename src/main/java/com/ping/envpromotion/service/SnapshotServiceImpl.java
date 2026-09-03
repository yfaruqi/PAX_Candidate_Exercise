package com.ping.envpromotion.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.ping.envpromotion.model.Environment;
import com.ping.envpromotion.model.Snapshot;
import com.ping.envpromotion.repository.EnvironmentRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;

@Service
public class SnapshotServiceImpl implements SnapshotService {

    private final EnvironmentRepository environmentRepository;
    private final DeepCopyService deepCopyService;
    private final Cache<String, Snapshot> snapshotsByEnvironment = Caffeine.newBuilder()
            .maximumSize(100)
            //add expire policy
            .build();

    public SnapshotServiceImpl(EnvironmentRepository environmentRepository, DeepCopyService deepCopyService) {
        this.environmentRepository = environmentRepository;
        this.deepCopyService = deepCopyService;
    }

    @Override
    public Snapshot snapshot(String environmentId) {
        if (environmentId == null) {
            throw new IllegalArgumentException("Environment does not exist: null");
        }
        return deepCopyService.copy(snapshotsByEnvironment.get(environmentId, this::loadSnapshot));
    }

    private Snapshot loadSnapshot(String environmentId) {
        if (!environmentRepository.exists(environmentId)) {
            throw new IllegalArgumentException("Environment does not exist: " + environmentId);
        }

        Environment environment = environmentRepository.findById(environmentId);
        if (environment == null) {
            throw new IllegalArgumentException("Environment does not exist: " + environmentId);
        }

        Snapshot snapshot = new Snapshot();
        snapshot.setEnvironmentId(environmentId);
        snapshot.setVariables(new HashMap<>(environment.getVariables()));
        snapshot.setApplications(new ArrayList<>(environment.getApplications()));
        snapshot.setAuthenticationPolicies(new ArrayList<>(environment.getAuthenticationPolicies()));
        snapshot.setConnections(new ArrayList<>(environment.getConnections()));
        snapshot.setFlows(new ArrayList<>(environment.getFlows()));
        return snapshot;
    }
}
