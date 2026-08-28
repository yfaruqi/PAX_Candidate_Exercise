package com.ping.envpromotion.service;

import com.ping.envpromotion.model.Snapshot;
import com.ping.envpromotion.repository.EnvironmentRepository;
import org.springframework.stereotype.Service;

@Service
public class SnapshotServiceImpl implements SnapshotService {

    private final EnvironmentRepository environmentRepository;

    public SnapshotServiceImpl(EnvironmentRepository environmentRepository) {
        this.environmentRepository = environmentRepository;
    }

    @Override
    public Snapshot snapshot(String environmentId) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
